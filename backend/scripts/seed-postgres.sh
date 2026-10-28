#!/bin/bash
# One-shot PostgreSQL seeding, run by the `seed-postgres` compose service.
# Connection comes from PGHOST / PGDATABASE / PGUSER / PGPASSWORD.
# Seeds only an empty database, so it is safe to run on every `docker compose up`.

set -euo pipefail

# The healthcheck can pass while init.sql is still running (it only uses the
# local socket), so wait until the schema is reachable over the network.
echo "[seed-postgres] Waiting for schema..."
until psql -tAc "SELECT to_regclass('public.reports')" 2>/dev/null | grep -q reports; do
  sleep 2
done

if [ "$(psql -tAc 'SELECT EXISTS (SELECT 1 FROM schools)')" = "t" ]; then
  echo "[seed-postgres] Database already has data, skipping."
  exit 0
fi

echo "[seed-postgres] Seeding..."
# Single transaction: a failure leaves the database empty, so the next run retries.
psql -v ON_ERROR_STOP=1 --single-transaction -q \
  -f /seed/seed_schools.sql \
  -f /seed/seed_companies.sql \
  -f /seed/seed_users_schools.sql \
  -f /seed/seed_reviews.sql \
  -f /seed/seed_schools_reviews.sql \
  -f /seed/seed_internship_reviews.sql \
  -f /seed/seed_user_companies.sql \
  -f /seed/seed_forum.sql \
  -f /seed/seed_likes.sql \
  -f /seed/update_averages.sql

echo "[seed-postgres] Done."
