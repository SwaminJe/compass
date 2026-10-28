#!/bin/bash

# ============================================================
# COMPASS — Setup des bases pour le développement local
# Démarre PostgreSQL et Neo4j (docker-compose.yml à la racine du repo)
# et attend que les données de test soient injectées.
# Le seeding est fait par les conteneurs seed-postgres et seed-neo4j :
# ils ne touchent pas une base qui contient déjà des données.
# ============================================================

set -e

# Toujours travailler depuis la racine du repo, où se trouve docker-compose.yml
cd "$(dirname "$0")/.."

if [ ! -f .env ]; then
  echo "Pas de .env : création avec les identifiants de dev..."
  cat > .env <<'ENV'
# Identifiants de dev : identiques aux application.properties des services
POSTGRES_DB=compass
POSTGRES_USER=compass
POSTGRES_PASSWORD=compass-admin
NEO4J_PASSWORD=compass-admin
MISTRAL_API_KEY=
PUBLIC_URL=http://localhost
CORS_ORIGINS=http://localhost:4200
ENV
fi

echo "Démarrage des bases et du seeding..."
docker compose up -d neo4j postgres seed-postgres seed-neo4j

echo "Attente de la fin du seeding..."
for seeder in compass-seed-postgres compass-seed-neo4j; do
  code="$(docker wait "$seeder")"
  if [ "$code" != "0" ]; then
    echo "❌ $seeder a échoué (code $code). Logs :"
    docker logs --tail 20 "$seeder"
    exit 1
  fi
done

echo ""
echo "✅ Setup terminé !"
echo "   PostgreSQL : localhost:5432"
echo "   Neo4j      : localhost:7474 / localhost:7687"
