#!/usr/bin/env bash
# Bootstrap the first Let's Encrypt certificate (chicken-and-egg: nginx needs a
# cert to start, certbot needs nginx up to answer the ACME challenge).
# Usage: ./init-letsencrypt.sh [--staging]
#   Run once with --staging to validate the flow without hitting LE rate limits,
#   then rerun without it for the real certificate.
set -euo pipefail

cd "$(dirname "$0")"

if [ ! -f .env ]; then
  echo "ERROR: .env not found (copy .env.example to .env and fill it in)." >&2
  exit 1
fi
set -a; . ./.env; set +a

domain="${DOMAIN:-compass.lucasbonnet.fr}"
email="${CERTBOT_EMAIL:-}"
staging="${1:-}"
compose="docker compose"
cert_path="/etc/letsencrypt/live/$domain"

echo "### Creating a temporary self-signed certificate so nginx can start ..."
$compose run --rm --entrypoint \
  "sh -c 'mkdir -p $cert_path && openssl req -x509 -nodes -newkey rsa:2048 -days 1 \
    -keyout $cert_path/privkey.pem -out $cert_path/fullchain.pem -subj \"/CN=$domain\"'" \
  certbot

echo "### Starting nginx ..."
$compose up -d nginx

echo "### Removing the temporary certificate ..."
$compose run --rm --entrypoint \
  "rm -rf /etc/letsencrypt/live/$domain /etc/letsencrypt/archive/$domain /etc/letsencrypt/renewal/$domain.conf" \
  certbot

echo "### Requesting the real certificate from Let's Encrypt ..."
staging_arg=""
[ "$staging" = "--staging" ] && staging_arg="--staging"
if [ -n "$email" ]; then email_arg="--email $email"; else email_arg="--register-unsafely-without-email"; fi

$compose run --rm --entrypoint \
  "certbot certonly --webroot -w /var/www/certbot $staging_arg $email_arg \
    -d $domain --rsa-key-size 2048 --agree-tos --no-eff-email --force-renewal" \
  certbot

echo "### Reloading nginx with the new certificate ..."
$compose exec nginx nginx -s reload

echo "### Done. Now run: docker compose up -d --build"
