# ============================================================
# COMPASS - Setup des bases pour le developpement local (PowerShell / Docker Desktop)
# Demarre PostgreSQL et Neo4j (docker-compose.yml a la racine du repo)
# et attend que les donnees de test soient injectees.
# Le seeding est fait par les conteneurs seed-postgres et seed-neo4j :
# ils ne touchent pas une base qui contient deja des donnees.
# ============================================================

$ErrorActionPreference = "Stop"

# Toujours travailler depuis la racine du repo, ou se trouve docker-compose.yml
Set-Location (Join-Path $PSScriptRoot "..")

if (-not (Test-Path .env)) {
    Write-Host "Pas de .env : creation avec les identifiants de dev..."
    @"
# Identifiants de dev : identiques aux application.properties des services
POSTGRES_DB=compass
POSTGRES_USER=compass
POSTGRES_PASSWORD=compass-admin
NEO4J_PASSWORD=compass-admin
MISTRAL_API_KEY=
PUBLIC_URL=http://localhost
CORS_ORIGINS=http://localhost:4200
"@ | Set-Content -Encoding ascii .env
}

Write-Host "Demarrage des bases et du seeding..."
docker compose up -d neo4j postgres seed-postgres seed-neo4j
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host "Attente de la fin du seeding..."
foreach ($seeder in @("compass-seed-postgres", "compass-seed-neo4j")) {
    $code = docker wait $seeder
    if ($code -ne "0") {
        Write-Host "$seeder a echoue (code $code). Logs :"
        docker logs --tail 20 $seeder
        exit 1
    }
}

Write-Host ""
Write-Host "Setup termine !"
Write-Host "   PostgreSQL : localhost:5432"
Write-Host "   Neo4j      : localhost:7474 / localhost:7687"
