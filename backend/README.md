# Compass

---

## Prérequis

- [Docker](https://www.docker.com/) et Docker Compose
- [Java 21](https://adoptium.net/)
- [Maven](https://maven.apache.org/)
- [psql](https://www.postgresql.org/download/) (client PostgreSQL)

---

## Installation

Demande les credentials Firebase à l'équipe et place le fichier `firebase-service-account.json` dans :

```
Authentication/src/main/resources/
Core/src/main/resources/
Graph/src/main/resources/
Moderation/src/main/resources/
```

---

## Setup des bases de données

Lance le script de setup — il démarre Docker, attend que les services soient prêts et injecte toutes les données de test :

```bash
chmod +x setup.sh
./setup.sh
```

Pour repartir de zéro :

```bash
docker compose down -v && ./setup.sh
```

---

## Run

```bash
docker compose up -d
```

```bash
cd Authentication
quarkus:dev
```

```bash
cd Graph
quarkus:dev -Ddebug=5006
```

```bash
cd Core
quarkus:dev -Ddebug=5007
```

```bash
cd Moderation
quarkus:dev -Ddebug=5008
```

Configure ces ports dans les run/debug configurations de ton IDE.

---

## Services

| Service    | Port | Swagger                       |
|------------|------|-------------------------------|
| Auth       | 8080 | http://localhost:8080/swagger |
| Graph      | 8081 | http://localhost:8081/swagger |
| Core       | 8082 | http://localhost:8082/swagger |
| Moderation | 8083 | http://localhost:8083/swagger |

---

## Documentation des APIs
- [Core](./Core/README.md) — Profil utilisateur

---

## Bases de données

| Service    | Port | User    | Password      | Base    |
|------------|------|---------|---------------|---------|
| PostgreSQL | 5432 | compass | compass-admin | compass |
| Neo4j UI   | 7474 | neo4j   | compass-admin | —       |
| Neo4j      | 7687 | neo4j   | compass-admin | —       |