# ============================================================
# COMPASS - Script de setup complet (PowerShell / Docker Desktop)
# Lance Docker, attend que les services soient prets,
# puis injecte toutes les donnees de test
# ============================================================

$ErrorActionPreference = "Stop"

Write-Host "Demarrage de Docker..."
docker compose up -d

Write-Host "Attente que PostgreSQL soit pret..."
do {
    Start-Sleep -Seconds 1
    docker exec postgres-compass pg_isready -U compass | Out-Null
} until ($LASTEXITCODE -eq 0)
Write-Host "PostgreSQL est pret"

Write-Host "Attente que Neo4j soit pret..."
do {
    Start-Sleep -Seconds 2
    docker exec neo4j-compass cypher-shell -u neo4j -p compass-admin "RETURN 1" | Out-Null
} until ($LASTEXITCODE -eq 0)
Write-Host "Neo4j est pret"

Write-Host "Injection des donnees PostgreSQL..."

$seedFiles = @(
    "seed/seed_schools.sql",
    "seed/seed_companies.sql",
    "seed/seed_users_schools.sql",
    "seed/seed_reviews.sql",
    "seed/seed_schools_reviews.sql",
    "seed/seed_internship_reviews.sql",
    "seed/seed_user_companies.sql",
    "seed/seed_forum.sql",
    "seed/seed_likes.sql"
)

foreach ($file in $seedFiles) {
    Get-Content $file | docker exec -i postgres-compass psql -U compass -d compass
}

Write-Host "Mise a jour des moyennes..."
$updateQuery = @"
UPDATE schools s SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'),
    rating_courses_avg = COALESCE((SELECT AVG(sr.rating_courses) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_job_market_avg = COALESCE((SELECT AVG(sr.rating_job_market) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_teaching_avg = COALESCE((SELECT AVG(sr.rating_teaching) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_workload_avg = COALESCE((SELECT AVG(sr.rating_workload) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_faculty_avg = COALESCE((SELECT AVG(sr.rating_faculty) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0);

UPDATE companies c SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN internship_reviews ir ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN internship_reviews ir ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'),
    rating_atmosphere_avg = COALESCE((SELECT AVG(ir.rating_atmosphere) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    rating_supervision_avg = COALESCE((SELECT AVG(ir.rating_supervision) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    rating_tasks_avg = COALESCE((SELECT AVG(ir.rating_tasks) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0);
"@

$updateQuery | docker exec -i postgres-compass psql -U compass -d compass

Write-Host "PostgreSQL seede"

Write-Host "Injection des donnees Neo4j..."
Get-Content seed/seed_neo4j.cypher | docker exec -i neo4j-compass cypher-shell -u neo4j -p compass-admin
Write-Host "Neo4j seede"

Write-Host ""
Write-Host "Setup termine !"
Write-Host "   PostgreSQL : localhost:5432"
Write-Host "   Neo4j      : localhost:7474 / localhost:7687"