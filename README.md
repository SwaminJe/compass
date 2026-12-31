<div align="center">

<img src="frontend/public/favicon-192.png" alt="Compass logo" width="140" />

# Compass

**Find the school or company that suits you, based on student reviews.**

[**Live demo → compass.lucasbonnet.fr**](https://compass.lucasbonnet.fr)

![Angular](https://img.shields.io/badge/Angular-20-DD0031?logo=angular&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4-06B6D4?logo=tailwindcss&logoColor=white)
![D3.js](https://img.shields.io/badge/D3.js-7-F9A03C?logo=d3&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Quarkus](https://img.shields.io/badge/Quarkus-microservices-4695EB?logo=quarkus&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Neo4j](https://img.shields.io/badge/Neo4j-5-4581C3?logo=neo4j&logoColor=white)
![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?logo=docker&logoColor=white)

</div>

Compass is a web platform where students rate schools and internships, explore which companies take interns from which schools, and discuss on a forum. It was built by a team of four EPITA students as an advanced proof of concept. The user interface is in French.

---

## Features

- **Search** schools and companies by name, city, tag and rating.
- **Interactive graph** of school ↔ company relationships, built with D3.
- **Reviews** of schools and internships, which can be posted anonymously and reported.
- **Forum** attached to each school and company.
- **Favorites** and **user profiles**.
- **Back office** for administrators: review and forum moderation, management of schools and companies, banned accounts.

## Screenshots

| Graph | Search | Profile |
|---|---|---|
| ![Graph view](docs/screenshots/graph.png) | ![Search results](docs/screenshots/search.png) | ![User profile](docs/screenshots/profile.png) |

---

## Architecture

```mermaid
flowchart LR
    U([Browser]) -->|HTTPS| H[Host nginx<br/>TLS termination]
    subgraph VPS
        H -->|127.0.0.1:8000| N[nginx container]
        subgraph Docker Compose
            N -->|/| F[Angular frontend<br/>Node server]
            N -->|/api/auth| A[Authentication]
            N -->|/api/graph| G[Graph]
            N -->|/api/core| C[Core]
            N -->|/api/mod| M[Moderation]
            C --> G
            C --> M
            C --> PG[(PostgreSQL)]
            G --> NEO[(Neo4j)]
        end
    end
    A & G & C & M --> FB[(Firebase Auth<br/>and Firestore)]
    C --> API[French company<br/>search API]
    A & C -.->|off by default| BR[Brevo emails]
    M -.->|dev profile only| MI[Mistral AI]
```

| Service | Port | Storage | Role |
|---|---|---|---|
| [Authentication](backend/Authentication/README.md) | 8080 | Firebase Auth, Firestore | Accounts, login, roles, bans |
| [Graph](backend/Graph/README.md) | 8081 | Neo4j | School ↔ company graph |
| [Core](backend/Core/README.md) | 8082 | PostgreSQL | Schools, companies, reviews, forum, likes, profiles, search |
| [Moderation](backend/Moderation/README.md) | 8083 | none | Text classification with Mistral |

More detail: [backend README](backend/README.md) and [frontend README](frontend/README.md).

---

## Technical choices

| Choice | Why |
|---|---|
| **Angular 20** (standalone components, signals, zoneless) | A structured framework that lets four people work on the same frontend with shared conventions. |
| **Tailwind CSS 4** | Styling next to the markup, with little custom CSS to maintain. |
| **D3.js** | We first drew the graph with Mermaid, then moved to D3 to control layout, interactions and keyboard navigation. |
| **Java 21 and Quarkus** | Typed backend, fast startup, built-in OpenAPI and dev mode. |
| **PostgreSQL** | Relational data: schools, companies, reviews, forum, likes. |
| **Neo4j** | Models "school sends interns to company" as a graph. |
| **Firebase Auth and Firestore** | No password storage or token signing to build ourselves. |
| **Docker Compose** | The whole stack starts with one command, locally and on the server. |
| **nginx** | One domain for the frontend and the four APIs. |

### What we would do differently

We made beginner mistakes, and they are worth stating:

- **Microservices were not needed.** A single backend would have been simpler to build, test and run for a project of this size.
- **Neo4j was not needed either.** PostgreSQL could have handled these relationships.
- **Services should own their data.** Authentication and Core both read the same Firestore `users` collection, which couples them. We had not taken our software architecture courses yet.

### About AI moderation

The Moderation service classifies reviews and forum messages with Mistral. It only calls Mistral in the Quarkus `dev` profile. This is deliberate: we did not want to expose an AI agent on a public deployment. The live demo therefore publishes content automatically, and reporting and the back office remain available.

---

## Getting started

### Prerequisites

- Docker and Docker Compose
- Java 21 and **Maven 3.9** (Maven 3.10 rejects a duplicated plugin declaration in `backend/Moderation/pom.xml`)
- Node.js 24
- A `firebase-service-account.json` file in `src/main/resources/` of each of the four services. They do not start without it, and it is not part of the repository.

### Option A: development mode

Databases run in Docker, services and frontend run on your machine.

```bash
# Databases and test data (creates a .env with development credentials)
cd backend
chmod +x setup.sh
./setup.sh            # Windows: .\setup.ps1
```

Start each service in its own terminal, from `backend/`:

```bash
cd Authentication && mvn quarkus:dev -Ddebug=5005
cd Graph          && mvn quarkus:dev -Ddebug=5006
cd Core           && mvn quarkus:dev -Ddebug=5007
cd Moderation     && mvn quarkus:dev -Ddebug=5008
```

Then the frontend:

```bash
cd frontend
npm ci
npm start             # http://localhost:4200
```

Each service serves its API documentation at `/swagger`.

### Option B: full stack in Docker

From the repository root:

```bash
cp backend/.env.example .env
```

In `.env`, set the database passwords and `PUBLIC_URL=http://localhost:8000`. If `setup.sh` already created the file, set that `PUBLIC_URL` and remove the `CORS_ORIGINS` line.

The frontend image only accepts the production domain. To use it locally, create a `docker-compose.override.yml` (do not commit it):

```yaml
services:
  frontend:
    environment:
      - NG_ALLOWED_HOSTS=localhost
```

```bash
docker compose up -d --build
```

The application is then on http://localhost:8000.

### Tests

```bash
cd backend && mvn test
cd frontend && npm test
```

Current state: the Core unit tests pass. Some Graph unit tests fail, the `@QuarkusTest` suites need the Firebase file, and the frontend specs are not yet adapted to zoneless mode.

---

## Deployment and infrastructure

The demo runs on an **Oracle Cloud VPS**.

- **Containers:** the Docker Compose stack of this repository. Every port is bound to `127.0.0.1`.
- **Reverse proxy:** an nginx on the host terminates TLS with a **Let's Encrypt** certificate (certbot) and forwards to the nginx container.
- **DNS:** the `compass.lucasbonnet.fr` subdomain points to the server.
- **Firewall:** Oracle Cloud network rules, then `ufw` on the machine.
- **SSH:** hardened, on a non-default port to reduce bot scans.

Deployment is manual:

```bash
git pull
docker compose up -d --build
```

The GitLab pipeline ([.gitlab-ci.yml](.gitlab-ci.yml)) builds the backend and the frontend and checks merge request titles. It does not run tests or deploy yet.

---

## My contribution (Lucas Bonnet)

I touched most parts of the project, with a focus on **frontend, DevOps and infrastructure**.

**Frontend**
- The D3 graph: rendering, "magnetic" node interactions, keyboard navigation, and its connection to the backend.
- The search system and its filters.
- The landing and search pages, and the redesign of the profile page.

**DevOps and infrastructure**
- Dockerfiles for the services and the frontend.
- The Docker Compose stack, database seeding containers and nginx routing.
- The first CI pipeline.
- The full VPS setup and deployment described above.

## Team

| Member | Main areas |
|---|---|
| **Lucas Bonnet** | Frontend, DevOps, infrastructure |
| **Lili Dhalluin** | Backend: Core, moderation, emails, profiles, test data, tests |
| **Lou Vigier** | Backend: authentication, graph, search, forum, likes. Frontend: forum, information pages, password reset |
| **Calvin Hamelin** | Frontend: authentication page, header, first profile page, favorites, back office |

## Credits

- School and company banner photos come from Wikimedia Commons. Authors and licenses are listed in [credits.json](frontend/public/entitybanner/credits.json).
- School and company logos are trademarks of their respective owners.
