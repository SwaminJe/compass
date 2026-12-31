# Compass — Backend

Compass backend: four Java 21 / Quarkus microservices, grouped in a multi-module Maven project (`pom.xml` in this folder).

← [Back to the project README](../README.md)

| Service | Port | Storage | Role | Documentation |
|---|---|---|---|---|
| Authentication | 8080 | Firebase Auth + Firestore | User accounts, login, roles | [Authentication/README.md](./Authentication/README.md) |
| Graph | 8081 | Neo4j | School ↔ company graph, search in the graph | [Graph/README.md](./Graph/README.md) |
| Core | 8082 | PostgreSQL | Schools, companies, reviews, forum, likes, profiles, search | [Core/README.md](./Core/README.md) |
| Moderation | 8083 | — | Automatic moderation of reviews and messages (Mistral, dev profile only) | [Moderation/README.md](./Moderation/README.md) |

---

## Architecture

The frontend calls Authentication, Graph and Core directly. Moderation is only called by Core. Services talk to each other over HTTP, using Core's `compass.graph.url` and `compass.moderation.url` (`localhost` by default, compose service names in Docker):

- **Core → Moderation:** when a review, thread or forum message is created, Core asks for a classification (`ok`, `incertain`, `rejete`), unless auto-approval is on (see [Moderation and auto-approval](#moderation-and-auto-approval)). If Moderation does not answer with a 2xx status, the content is saved as `pending` for manual review.
- **Core → Graph:** Core mirrors the creation, update and deletion of schools and companies into Neo4j, as well as their averages after recalculation.
- **Core → French company search API** (`recherche-entreprises.api.gouv.fr`): used by `GET /companies/external-search`.
- **Core, Authentication → Brevo:** transactional emails, disabled by default (see [Emails](#emails-brevo-disabled-by-default)).

---

## Authentication

- Accounts are managed by **Firebase Authentication**. Each user has a document in the Firestore `users` collection, which holds their role.
- The Authentication service handles registration and login, and returns a Firebase token (`token`) and a `refreshToken`.
- Protected endpoints expect the header:

  ```
  Authorization: Bearer <token>
  ```

- Each service verifies the token itself with the Firebase Admin SDK, then reads the role in Firestore when needed:

| Level | Condition | Error otherwise |
|---|---|---|
| Token | Valid Firebase token | 401 |
| Registered user | Role `user` or `admin` | 403 |
| Admin | Role `admin` | 403 |

Existing roles: `user`, `admin`, `anonymous` (account created with `POST /users/anonymous`), `banned`.

A `banned` account is refused on every route that requires a token, as well as on login and refresh. The response is a 403 with the body `{ "code": "ACCOUNT_BANNED" }`, which the frontend uses to log the user out.

---

## Prerequisites

- Java 21
- Maven 3.9, as used by the CI. There is no `mvnw` wrapper, and Maven 3.10 rejects a duplicated plugin declaration in `Moderation/pom.xml`.
- [Docker](https://www.docker.com/) and Docker Compose

---

## Installation

### Firebase credentials

Place the `firebase-service-account.json` file in:

```
Authentication/src/main/resources/
Graph/src/main/resources/
Core/src/main/resources/
Moderation/src/main/resources/
```

This file is ignored by git. The four services do not start without it.

### Mistral key (optional)

Mistral is only called in the dev profile, with a key given in the `MISTRAL_API_KEY` environment variable, and only when Core's auto-approval is off. See [Moderation and auto-approval](#moderation-and-auto-approval).

---

## Databases

The `docker-compose.yml` at the **repository root** defines the whole stack (databases, services, frontend, nginx). `docker compose` commands work from the root or any subfolder. Credentials come from the `.env` file at the root (template: [.env.example](./.env.example)).

| Compose service | Role |
|---|---|
| `neo4j` | Neo4j for Graph |
| `postgres` | PostgreSQL for Core (schema created by `init.sql` on first start) |
| `seed-postgres`, `seed-neo4j` | Load the data from `seed/` on startup, only if the database is empty |
| `postgres-test` | PostgreSQL for Core's integration tests. Started on demand only. |
| `authentication`, `graph`, `core`, `moderation` | The four services built as containers |
| `frontend`, `nginx` | The frontend and the reverse proxy |

All ports are published on `127.0.0.1` only.

For local development, only the databases run in Docker. Services are started with `mvn quarkus:dev` (see below).

### First run: databases and test data

```bash
chmod +x setup.sh
./setup.sh
```

On Windows (PowerShell), use `.\setup.ps1` instead of `./setup.sh`.

The script creates a development `.env` if none exists, starts PostgreSQL and Neo4j, then waits for `seed-postgres` and `seed-neo4j` to load the test data.

The Quarkus services use the development credentials of their `application.properties`: `compass` / `compass-admin` for PostgreSQL, `neo4j` / `compass-admin` for Neo4j. If you write the `.env` yourself, keep these values (`POSTGRES_USER`, `POSTGRES_PASSWORD`, `NEO4J_PASSWORD`), otherwise `mvn quarkus:dev` cannot connect. Passwords are only applied when the volumes are created: to change them later, start from scratch.

### Back-office test data

`seed/seed_backoffice_test.sql` is not run by `seed-postgres`: run it by hand. It creates reviews, threads and forum replies in every moderation state (awaiting AI, reported, rejected by AI, rejected by an admin, published). It can be run again: it first deletes its own rows.

```bash
docker exec -i postgres-compass psql -U compass -d compass < seed/seed_backoffice_test.sql
```

On Windows (PowerShell):

```powershell
Get-Content seed\seed_backoffice_test.sql | docker exec -i postgres-compass psql -U compass -d compass
```

The authors are fake uids: they show as "Anonymous" and cannot be banned. To test banning, pass the uid of a test Firebase account with `-v ban_uid=<uid>` after `psql`. `seed/cleanup_backoffice_test.sql` removes this data.

### Next runs

```bash
docker compose up -d neo4j postgres
```

### Running the whole stack in Docker

See [Option B](../README.md#option-b-full-stack-in-docker) for the `.env` values and the frontend override needed locally.

```bash
docker compose up -d
```

The four services then run as containers on ports 8080 to 8083. Stop them before starting services with `mvn quarkus:dev`, otherwise the ports are taken:

```bash
docker compose stop authentication graph core moderation frontend nginx
```

### Starting from scratch

Removes the containers **and the database data**, then recreates them:

```bash
docker compose down -v
./setup.sh
```

### Updating an existing database

`init.sql` only runs when the volume is created. When it changes, existing databases are updated with the scripts in `scripts/`, without data loss:

| Script | Adds |
|---|---|
| `migrate-admin-decision.sql` | `pending_since` and `admin_decision_at` columns on `reviews` and `forum_messages` |

```bash
docker exec -i postgres-compass psql -U compass -d compass < scripts/migrate-admin-decision.sql
```

The scripts can be run again (`ADD COLUMN IF NOT EXISTS`). Run them before deploying the Core version that uses these columns: Hibernate is in `validate` mode and Core does not start if a column is missing.

### Connections

| Database | Port | Database name |
|---|---|---|
| PostgreSQL | 5432 | `compass` |
| PostgreSQL (tests) | 5434 | `compass_test` |
| Neo4j (web interface) | 7474 | — |
| Neo4j (bolt) | 7687 | — |

---

## Running the services

Start each service from its own folder (the Firebase file path is relative to it), in a separate terminal:

```bash
cd Authentication
mvn quarkus:dev -Ddebug=5005
```

```bash
cd Graph
mvn quarkus:dev -Ddebug=5006
```

```bash
cd Core
mvn quarkus:dev -Ddebug=5007
```

```bash
cd Moderation
mvn quarkus:dev -Ddebug=5008
```

`-Ddebug` sets the debug port, so that the four services can run at the same time.

In IntelliJ, the `.run/` configurations (Authentication, Graph, Core, Moderation) run the same commands with the same debug ports.

| Service | URL | Swagger |
|---|---|---|
| Authentication | http://localhost:8080 | http://localhost:8080/swagger |
| Graph | http://localhost:8081 | http://localhost:8081/swagger |
| Core | http://localhost:8082 | http://localhost:8082/swagger |
| Moderation | http://localhost:8083 | http://localhost:8083/swagger |

Swagger documents the request and response schemas of every endpoint.

---

## Configuration

Each service is configured in `src/main/resources/application.properties`.

Quarkus profiles:

| Profile | When |
|---|---|
| `dev` | `mvn quarkus:dev` |
| `test` | `mvn test` / `mvn verify` |
| `prod` | Packaged jar (for example in the Docker containers) |

Properties can be overridden with environment variables (Quarkus convention), as `docker-compose.yml` does.

### Environment variables

| Variable | Service | Role |
|---|---|---|
| `MISTRAL_API_KEY` | Moderation | Mistral API key, read in the dev profile only. Optional. |
| `COMPASS_MODERATION_AUTO_APPROVE` | Core | `true` to approve content without calling Moderation. In Docker, set `MODERATION_AUTO_APPROVE` in `.env`. |
| `FIREBASE_SERVICE_ACCOUNT_PATH` | All | Path of `firebase-service-account.json` (used by `docker-compose.yml`) |
| `QUARKUS_DATASOURCE_JDBC_URL` | Core, Moderation | PostgreSQL JDBC URL (used by `docker-compose.yml`) |
| `QUARKUS_NEO4J_URI` | Graph | Neo4j URI (used by `docker-compose.yml`) |
| `COMPASS_GRAPH_URL` | Core | Graph URL (`http://localhost:8081` by default, `http://graph:8081` in `docker-compose.yml`) |
| `COMPASS_MODERATION_URL` | Core | Moderation URL (`http://localhost:8083` by default, `http://moderation:8083` in `docker-compose.yml`) |
| `MAIL_ENABLED` | Core, Authentication | `true` to actually send emails. `false` by default. |
| `BREVO_API_KEY` | Core, Authentication | Brevo API key. Optional. |
| `MAIL_SENDER_EMAIL` | Core, Authentication | Sender address of the site, validated in Brevo. Optional. |
| `MAIL_SENDER_NAME` | Core, Authentication | Sender name (`Compass` by default) |
| `MAIL_TEST_RECIPIENT` | Core, Authentication | If set, every email goes to this address instead of the real recipient. Optional. |
| `SITE_URL` | Core, Authentication | Site URL passed to the templates (`http://localhost:4200` by default) |
| `BREVO_TEMPLATE_FORUM_REPLY` | Core | Template id for "new message in your thread". Optional. |
| `BREVO_TEMPLATE_MESSAGE_PENDING` | Core | Template id for "message pending after reports". Optional. |
| `BREVO_TEMPLATE_ACCOUNT_BANNED` | Authentication | Template id for "account banned". Optional. |

Locally with `mvn quarkus:dev`, none of these is required: the defaults already point to `localhost`.

### Moderation and auto-approval

Two settings decide what happens to new content:

| Property | Service | Value |
|---|---|---|
| `compass.moderation.auto-approve` | Core | `false` by default, `true` under `%dev` |
| `mistral.enabled` | Moderation | `false` by default, `true` under `%dev` |

- **Locally with `mvn quarkus:dev`**, content is approved directly: Core does not call Moderation. To test Mistral, start Core with auto-approval off and give Moderation a key:

  ```bash
  # in Core/
  COMPASS_MODERATION_AUTO_APPROVE=false mvn quarkus:dev -Ddebug=5007
  # in Moderation/
  MISTRAL_API_KEY=<your key> mvn quarkus:dev -Ddebug=5008
  ```

- **Outside the dev profile**, Moderation never calls Mistral and answers `503`. Without auto-approval, Core then saves the content as `pending` with the reason "Modération automatique indisponible, revue manuelle nécessaire.".

### Emails (Brevo): disabled by default

Core and Authentication send emails with Brevo's transactional API (`POST https://api.brevo.com/v3/smtp/email`). Templates are created in Brevo; the backend only passes their id and parameters.

| Trigger | Service | Recipient |
|---|---|---|
| A visible message is posted in a thread by someone other than its author | Core | Thread author |
| A message goes from `visible` to `pending` after 3 distinct reports | Core | Message author |
| An account is banned (`PATCH /users/{uid}/ban`) and was not already | Authentication | Banned user |

| Property | Value |
|---|---|
| `mail.enabled` | `false` by default: no email is sent. Set it to `true` explicitly (`MAIL_ENABLED=true`). |
| `mail.brevo.api-key`, `mail.sender.email`, `mail.template.*` | Optional. If one is missing, the email is skipped and a warning is logged. |
| `mail.test-recipient` | Optional. Redirects every email to one address, to test without writing to real users. |
| `mail.brevo.sandbox` | `false` by default. When `true` (`MAIL_BREVO_SANDBOX=true`), Brevo validates the request without sending (sandbox mode, header `X-Sib-Sandbox: drop`). |
| `mail.brevo.url` | Brevo API URL. Can be overridden (`MAIL_BREVO_URL`) to simulate an outage. |

The services start without any Brevo variable. A sending failure (Brevo unavailable, network error, error response) is logged and never blocks the main action. In Core, the email is sent after the transaction commits. Logs contain neither the API key nor email addresses, only the recipient's uid.

`docker-compose.yml` does not forward the mail variables to the containers: emails cannot be enabled there without adding them.

---

## Tests

From this folder, unit tests of all services:

```bash
mvn test
```

For a single service:

```bash
mvn test -pl Core
```

`@QuarkusTest` tests start on port 8081. If Graph is already running in `quarkus:dev`, add `-Dquarkus.http.test-port=0` to use a free port. They also need the Firebase credentials.

Core's integration tests need the test database, to start first:

```bash
docker compose up -d postgres-test
```

| Service | Tests |
|---|---|
| Authentication | Unit tests (Mockito) and `@QuarkusTest` with mocked services |
| Graph | Unit tests (Mockito) and `@QuarkusTest` with mocked services. Some unit tests currently fail. |
| Core | Unit tests (Mockito) and `*IT` integration tests (see [Core/README.md](./Core/README.md#tests)) |
| Moderation | None |

---

## CI and conventions

### GitLab CI

`.gitlab-ci.yml` (repository root) runs on merge requests, on the `main` and `qa` branches, and on demand:

| Job | What it does |
|---|---|
| `backend-build` | `mvn clean package -DskipTests` in `backend/` |
| `front-build` | `npm ci` then `npm run build` in `frontend/` |
| `mr-title-check` | Checks the merge request title (non-blocking) |

### Merge request and commit titles

```
<type>(<scope>): <description>
```

- `type`: `feat`, `fix`, `chore`, `hotfix`
- `scope`: `*`, `front`, `back`, `db`, `tests`, `ci`

Example: `feat(back): forum moderation`

### Code conventions

- Code, class, method and variable names in English.
- One package per layer in each service (`resource`, `service`, `repository`, `dto`, `entity`, `config`); in Core, one package per domain first.
- `@ApplicationScoped` beans, field injection with `@Inject`.
- Configuration read with `@ConfigProperty` on a field.
- DTOs as `record` or with Lombok.
- HTTP errors with `WebApplicationException(message, status)`.

---

## Deployment

See [Deployment and infrastructure](../README.md#deployment-and-infrastructure).
