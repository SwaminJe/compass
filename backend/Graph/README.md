# Graph

Graph of schools and companies in Neo4j, and search within this graph.

← [Back to the backend README](../README.md)

---

## At a glance

| | |
|---|---|
| Port | 8081 (debug 5006) |
| Swagger | http://localhost:8081/swagger |
| Storage | Neo4j (`bolt://localhost:7687`) |
| Start | `cd Graph && mvn quarkus:dev -Ddebug=5006` |

Start Neo4j with `docker compose up -d neo4j` from `backend/` (see the [backend README](../README.md#databases)).

---

## Model

| Element | Properties |
|---|---|
| `School` node | `id`, `name`, `ratingAvg`, `reviewCount` |
| `Company` node | `id`, `name`, `ratingAvg`, `reviewCount` |
| Relationship `(School)-[:SENDS_INTERNS]->(Company)` | `weight` |

- The `id`s are those of Core's schools and companies (UUID as text).
- Core creates, updates and deletes the nodes when an admin changes a school or company, and updates `ratingAvg` / `reviewCount` after recalculating the averages (`PATCH /{id}/stats`).
- `POST /sends-interns` creates the relationship with `weight = 1`, or adds 1 to `weight` if it already exists. Neither Core nor the frontend calls it yet: the current relationships come from the seed data.

---

## Endpoints

Request and response schemas: see Swagger (`/swagger`). Auth levels: see the [backend README](../README.md#authentication).

### Schools

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/schools` | None | List of schools |
| GET | `/schools/{id}` | None | One school |
| POST | `/schools` | Admin | Creates a school |
| PATCH | `/schools/{id}` | Admin | Updates a school |
| PATCH | `/schools/{id}/stats` | Registered user | Updates `ratingAvg` and `reviewCount` |
| DELETE | `/schools/{id}` | Admin | Deletes a school |

### Companies

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/companies` | None | List of companies |
| GET | `/companies/{id}` | None | One company |
| POST | `/companies` | Admin | Creates a company |
| PATCH | `/companies/{id}` | Admin | Updates a company |
| PATCH | `/companies/{id}/stats` | Registered user | Updates `ratingAvg` and `reviewCount` |
| DELETE | `/companies/{id}` | Admin | Deletes a company |

### School → company relationships

| Method | Path | Auth required | Description |
|---|---|---|---|
| POST | `/sends-interns` | Registered user | Creates the `SENDS_INTERNS` relationship (`schoolId`, `companyId`) or increments its weight |
| GET | `/sends-interns/company/{companyId}` | None | Relationships of a company |
| GET | `/sends-interns/school/{schoolId}` | None | Relationships of a school |

### Search

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/search?name=...&type=...` | None | Search by name. `type`: `SCHOOL`, `COMPANY` or `ALL` (default) |

---

## Configuration

`src/main/resources/application.properties`:

| Property | Role |
|---|---|
| `quarkus.http.port` | HTTP port (8081) |
| `quarkus.neo4j.uri` | Neo4j URI (`bolt://localhost:7687`) |
| `quarkus.neo4j.authentication.username` / `password` | Neo4j credentials |
| `firebase.service-account-path` | Path of `firebase-service-account.json` |

---

## Tests

```bash
mvn test -pl Graph
```

Run from `backend/`.

- `service/*Test`: unit tests (Mockito). Some currently fail.
- `resource/*Test`: `@QuarkusTest` on the endpoints, with the matching service mocked. Needs the Firebase credentials.
