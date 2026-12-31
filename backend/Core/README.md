# Core

Compass business data in PostgreSQL: schools, companies, reviews, forum, likes, profiles and search.

← [Back to the backend README](../README.md)

---

## At a glance

| | |
|---|---|
| Port | 8082 (debug 5007) |
| Swagger | http://localhost:8082/swagger |
| Storage | PostgreSQL (`jdbc:postgresql://localhost:5432/compass`) |
| Start | `cd Core && mvn quarkus:dev -Ddebug=5007` |

Start PostgreSQL with `docker compose up -d postgres` from `backend/` (see the [backend README](../README.md#databases)). The schema is created by `backend/init.sql`. Hibernate is in `validate` mode: it checks the schema at startup but does not create it.

---

## Code layout

One package per domain in `fr.compass.core`, split into layers such as `dto`, `entity`, `repository`, `resource` and `service`:

| Package | Content |
|---|---|
| `company` | Companies, external company search |
| `school` | Schools |
| `review` | Reviews (school and internship), reports, moderation and graph clients (`review/client`) |
| `forum` | Forum threads and messages |
| `mail` | Brevo client and forum emails |
| `like` | Liked schools and companies |
| `search` | Multi-criteria search |
| `user` | Profiles |
| `config` | Firebase, token and role checks |

---

## Endpoints

Request and response schemas: see Swagger (`/swagger`). The token is obtained with `POST /users/login` on the [Authentication](../Authentication/README.md) service.

Auth levels (details in the [backend README](../README.md#authentication)):

- **Token:** valid Firebase token.
- **Registered:** role `user` or `admin`.
- **Admin:** role `admin`.
- **Owner:** token whose uid is the one in the path.
- **Owner or admin:** author of the content, or role `admin`.

### Profile

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/profile/{uid}` | Optional | A user's profile: display name, picture (`profilePicture`, read in Firestore), profile fields (`description`, `birthDate`, `gender`, `currentJobPosition`, read in Firestore and visible to all), schools, companies, reviews, messages. Without a token or with another user's token, public profile: only published reviews and visible non-anonymous messages, `status` set to `null`. With the owner's token, full profile with statuses. |
| PATCH | `/profile/{uid}/reviews/{reviewId}` | Owner | Toggles the anonymous flag of a review |
| DELETE | `/profile/{uid}/reviews/{reviewId}` | Owner | Deletes a review |
| PATCH | `/profile/{uid}/messages/{messageId}` | Owner | Toggles the anonymous flag of a forum message |
| DELETE | `/profile/{uid}/messages/{messageId}` | Owner | Deletes a forum message |

### Schools

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/schools/{id}/card` | None | Partial card (shown in the graph) |
| GET | `/schools/{id}` | None | Full card (detail page) with reviews and forum |
| POST | `/schools` | Admin | Creates a school and syncs it to Graph |
| PATCH | `/schools/{id}` | Admin | Updates a school and syncs it to Graph |
| DELETE | `/schools/{id}` | Admin | Deletes a school and removes it from Graph |

### Companies

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/companies/{id}/card` | None | Partial card (shown in the graph) |
| GET | `/companies/{id}` | None | Full card (detail page) with reviews and forum |
| GET | `/companies/external-search?q=...` | None | Company search in the French company search API (`recherche-entreprises.api.gouv.fr`), 10 results |
| POST | `/companies` | Admin | Creates a company and syncs it to Graph |
| PATCH | `/companies/{id}` | Admin | Updates a company and syncs it to Graph |
| DELETE | `/companies/{id}` | Admin | Deletes a company and removes it from Graph |

### Reviews

Pagination: `page` (default `0`) and `size` (default `20`).

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/reviews/school/{schoolId}` | None | Reviews of a school (paginated) |
| GET | `/reviews/company/{companyId}` | None | Reviews of a company (paginated) |
| GET | `/reviews/{id}` | None | One review |
| POST | `/reviews/school` | Registered | Creates a school review, moderated on creation |
| POST | `/reviews/internship` | Registered | Creates an internship review, moderated on creation |
| POST | `/reviews/{id}/report` | Registered | Reports a review (`reason`) |
| PATCH | `/reviews/{id}` | Admin | Moderation decision: `status` = `published` or `rejected`, optional `reason` |
| GET | `/reviews/pending` | Admin | Pending reviews (paginated) |
| GET | `/reviews/rejected` | Admin | Rejected reviews (paginated) |
| GET | `/reviews/stats` | Admin | Moderation statistics |

Review statuses: `pending`, `published`, `rejected`.

### Forum

Pagination: `page` (default `0`) and `size` (default `20`).

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/forum/school/{schoolId}/threads` | None | Threads of a school |
| GET | `/forum/company/{companyId}/threads` | None | Threads of a company |
| POST | `/forum/threads` | Registered | Creates a thread (`schoolId` or `companyId`) and its first message, moderated on creation |
| PATCH | `/forum/threads/{id}` | Owner or admin | Updates a thread |
| DELETE | `/forum/threads/{id}` | Owner or admin | Deletes a thread |
| GET | `/forum/threads/{threadId}/messages` | None | Messages of a thread |
| POST | `/forum/threads/{threadId}/messages` | Registered | Adds a message, moderated on creation |
| PATCH | `/forum/messages/{id}` | Owner or admin | Updates a message |
| DELETE | `/forum/messages/{id}` | Owner or admin | Deletes a message. The first message of a thread cannot be deleted (400): delete the thread instead. |
| POST | `/forum/messages/{id}/report` | Registered | Reports a message |
| PATCH | `/forum/messages/{id}/status` | Admin | Moderation decision: `status` = `visible` or `rejected`, optional `reason` |
| GET | `/forum/messages/pending` | Admin | Pending messages (paginated) |
| GET | `/forum/messages/rejected` | Admin | Rejected messages (paginated) |
| GET | `/forum/messages/stats` | Admin | Moderation statistics |

Message statuses: `pending`, `visible`, `hidden`, `rejected`. Thread statuses: `pending`, `visible`, `hidden`, `rejected`.

### Likes

| Method | Path | Auth required | Description |
|---|---|---|---|
| POST | `/likes` | Registered | Likes a school (`schoolId`) or a company (`companyId`) |
| GET | `/likes` | Registered | Likes of the current user |
| DELETE | `/likes/school/{schoolId}` | Registered | Removes a school like |
| DELETE | `/likes/company/{companyId}` | Registered | Removes a company like |

### Search

| Method | Path | Auth required | Description |
|---|---|---|---|
| POST | `/search?page=0&size=20` | None | Search for schools and companies. Body: `name`, `cities`, `tags`, `type`, `ratings` (rating filters) |
| GET | `/search/facets?type=...` | None | Available filter values: `cities` and `tags` (school domains and company sectors) |

---

## Moderation

When a review, thread or message is created, Core sends the text to the [Moderation](../Moderation/README.md) service (`POST http://localhost:8083/moderation/review` or `/moderation/forum`) and sets the status from the answer:

| Moderation answer | Review | Thread / message | `aiDecision` (reviews and messages) |
|---|---|---|---|
| `ok` | `published` | `visible` | `ok` |
| `rejete` | `rejected` | `rejected` | `rejete` |
| `incertain` | `pending` | `pending` | `incertain` |
| HTTP status ≥ 300 or network error | `pending` | `pending` | `null` |

For `rejete` and `incertain`, the reason given by Moderation is saved as the rejection reason. If Moderation is unavailable, the saved reason is "Modération automatique indisponible, revue manuelle nécessaire.".

Outside the dev profile, Moderation always answers `503`: without auto-approval, all content becomes `pending` and waits for an admin decision.

### Auto-approval

With `compass.moderation.auto-approve=true`, Core does not call Moderation and treats every creation as an `ok` answer: reviews are `published`, threads and messages `visible`, with `aiDecision` set to `ok`.

| Environment | Default | Enable / disable |
|---|---|---|
| Dev profile (`mvn quarkus:dev`) | `true` | `COMPASS_MODERATION_AUTO_APPROVE` or `%dev.compass.moderation.auto-approve` in `application.properties` |
| Docker | `false` | `MODERATION_AUTO_APPROVE=true` in the root `.env` |
| Tests | `false` | — |

Reports stay active: a message or review reported by 3 distinct users goes back to `pending`. Auto-approved content is counted as approved by the AI in the moderation statistics.

### Moderation lists

`/reviews/pending`, `/reviews/rejected`, `/forum/messages/pending` and `/forum/messages/rejected` return, besides the content and reports:

| Field | Reviews | Messages | Description |
|---|---|---|---|
| `authorId` | Yes | Yes | Author uid, even for anonymous content (admin routes only) |
| `authorBanned` | Yes | Yes | `true` if the author's Firestore role is `banned` |
| `aiDecision` | Yes | Yes | `ok`, `incertain`, `rejete` or `null`: tells an AI rejection from an admin rejection |
| `isFirst` | No | Yes | `true` for the first message of a thread (the topic), `false` for a reply |

The reports of a content are deleted when it is published, and kept when it is rejected: a rejected content with reports was rejected after being reported.

### Moderation statistics

`/reviews/stats` and `/forum/messages/stats` return:

| Field | Computation |
|---|---|
| `averageDecisionTimeSeconds` | Average of `ai_decision_at - created_at`: AI decision time |
| `averageAdminDecisionTimeSeconds` | Average of `admin_decision_at - pending_since`: admin handling time |
| `aiValidatedCount`, `incertainValidatedCount`, `incertainTotalCount` | Number of contents per AI decision |

`pending_since` is filled when a content becomes `pending` (created as `incertain` or without a Moderation answer, or 3 reports). `admin_decision_at` is filled when an admin decides on a `pending` content. Databases created before these columns are updated with `scripts/migrate-admin-decision.sql` (see the [backend README](../README.md#updating-an-existing-database)).

### Banned accounts

Every route that requires a token, including "Owner or admin", refuses a `banned` account with a 403 `{ "code": "ACCOUNT_BANNED" }` (`config/AuthService`).

---

## Calls to other services

| Target | When |
|---|---|
| Moderation (`localhost:8083`) | Creation of a review, thread or message, unless auto-approval is on |
| Graph (`localhost:8081`) | Creation, update, deletion of a school or company (with the admin's token), and after recalculating averages (`PATCH /{id}/stats`, with the current request's token) |
| `recherche-entreprises.api.gouv.fr` | `GET /companies/external-search` |
| Brevo (`api.brevo.com`) | Forum emails, if `mail.enabled=true` (see [Emails](#emails)) |

A failed sync to Graph is written to the error output and does not block the request.

---

## Emails

Core sends two emails with Brevo (`mail/client/BrevoClient`). They are disabled by default (`mail.enabled=false`). See the [backend README](../README.md#emails-brevo-disabled-by-default) for the environment variables.

| Trigger | Recipient | Template |
|---|---|---|
| `POST /forum/threads/{threadId}/messages` creates a `visible` message, posted by someone other than the thread author | Thread author | `mail.template.forum-reply` |
| `POST /forum/messages/{id}/report` moves the message from `visible` to `pending` (3 distinct reports) | Message author | `mail.template.message-pending` |

- `ForumMessageService` fires a CDI event; `mail/service/ForumMailService` observes it after the transaction commits (`TransactionPhase.AFTER_SUCCESS`). No call to Brevo or Firebase happens during the transaction.
- The recipient's address and name are read with `FirebaseAuth.getUser(uid)`.
- If the message is anonymous, its author's name is replaced by "Un membre de Compass". The reason of the reports is never sent.
- A failure (Firebase, Brevo, network) is logged and does not change the result of the request.

---

## Configuration

`src/main/resources/application.properties`:

| Property | Role |
|---|---|
| `quarkus.http.port` | HTTP port (8082) |
| `quarkus.datasource.*` | PostgreSQL connection |
| `quarkus.hibernate-orm.database.generation` | `validate` |
| `compass.graph.url`, `compass.moderation.url` | URLs of the Graph and Moderation services |
| `compass.moderation.auto-approve` | Skips Moderation (see [Auto-approval](#auto-approval)) |
| `firebase.service-account-path` | Path of `firebase-service-account.json` |
| `mp.jwt.verify.issuer`, `mp.jwt.verify.publickey.location` | Reading of the Firebase token (forwarded to Graph when updating averages) |
| `mail.*` | Brevo emails, disabled by default (see [Emails](#emails)). `src/test/resources/application.properties` sets `mail.enabled=false`. |

---

## Tests

### Unit tests

```bash
mvn test -pl Core
```

Run from `backend/`. Mockito tests in `src/test/java/**/service/*Test.java`.

### Integration tests

The `*IT` tests (`CompanyResourceIT`, `SchoolResourceIT`, `ProfileResourceIT`) are run by the failsafe plugin during `mvn verify`.

Prerequisites:

- the `postgres-test` test database on port 5434:

  ```bash
  docker compose up -d postgres-test
  ```

- `firebase-service-account.json` in `Core/src/main/resources/`;
- network access to Firebase: the tests log in with test Firebase accounts to get real tokens.

Command, from `backend/`:

```bash
mvn verify -pl Core
```

The test configuration (`src/test/resources/application.properties`) recreates the `compass_test` schema on each run (`drop-and-create`) and loads `import-test.sql`.
