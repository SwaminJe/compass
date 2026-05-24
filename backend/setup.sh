#!/bin/bash

# ============================================================
# COMPASS — Script de setup complet
# Lance Docker, attend que les services soient prêts,
# puis injecte toutes les données de test
# ============================================================

set -e

echo "Démarrage de Docker..."
docker compose up -d

echo "Attente que PostgreSQL soit prêt..."
until docker exec postgres-compass pg_isready -U compass > /dev/null 2>&1; do
  sleep 1
done
echo "PostgreSQL est prêt"

echo "Attente que Neo4j soit prêt..."
until docker exec neo4j-compass cypher-shell -u neo4j -p compass-admin "RETURN 1" > /dev/null 2>&1; do
  sleep 2
done
echo "Neo4j est prêt"

echo "Injection des données PostgreSQL..."
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_schools.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_companies.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_users_schools.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_reviews.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_schools_reviews.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_internship_reviews.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_user_companies.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_forum.sql
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass -f seed/seed_likes.sql

echo "Mise à jour des rating_avg et review_count..."
PGPASSWORD=compass-admin psql -h localhost -p 5432 -U compass -d compass <<EOF
UPDATE schools s SET
    rating_avg = COALESCE((
        SELECT AVG(r.rating_global)
        FROM reviews r
        JOIN school_reviews sr ON sr.review_id = r.id
        WHERE sr.school_id = s.id AND r.status = 'published'
    ), 0),
    review_count = (
        SELECT COUNT(*)
        FROM reviews r
        JOIN school_reviews sr ON sr.review_id = r.id
        WHERE sr.school_id = s.id AND r.status = 'published'
    );

UPDATE companies c SET
    rating_avg = COALESCE((
        SELECT AVG(r.rating_global)
        FROM reviews r
        JOIN internship_reviews ir ON ir.review_id = r.id
        WHERE ir.company_id = c.id AND r.status = 'published'
    ), 0),
    review_count = (
        SELECT COUNT(*)
        FROM reviews r
        JOIN internship_reviews ir ON ir.review_id = r.id
        WHERE ir.company_id = c.id AND r.status = 'published'
    );
EOF
echo "✅ PostgreSQL seedé"

echo "Injection des données Neo4j..."
docker exec -i neo4j-compass cypher-shell -u neo4j -p compass-admin < seed/seed_neo4j.cypher
echo "Neo4j seedé"

echo ""
echo "Setup terminé !"
echo "   PostgreSQL : localhost:5432"
echo "   Neo4j      : localhost:7474 / localhost:7687"