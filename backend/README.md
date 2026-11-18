# Compass — Backend

Backend de Compass : 4 microservices Java 21 / Quarkus, regroupés dans un projet Maven multi-module (`pom.xml` dans ce dossier).

| Service | Port | Stockage | Rôle | Documentation |
|---|---|---|---|---|
| Authentication | 8080 | Firebase Auth + Firestore | Comptes utilisateurs, connexion, rôles | [Authentication/README.md](./Authentication/README.md) |
| Graph | 8081 | Neo4j | Graphe écoles ↔ entreprises, recherche dans le graphe | [Graph/README.md](./Graph/README.md) |
| Core | 8082 | PostgreSQL | Écoles, entreprises, avis, forum, likes, profils, recherche | [Core/README.md](./Core/README.md) |
| Moderation | 8083 | — | Modération automatique des avis et messages (Mistral, en dev uniquement) | [Moderation/README.md](./Moderation/README.md) |

---

## Architecture

Le frontend appelle directement Authentication, Graph et Core. Moderation n'est appelé que par Core. Les appels entre services se font en HTTP, vers les URLs `compass.graph.url` et `compass.moderation.url` de Core (`localhost` par défaut, noms des services compose dans Docker) :

- **Core → Moderation** : à la création d'un avis, d'un thread ou d'un message du forum, Core demande une classification (`ok`, `incertain`, `rejete`). Si Moderation ne répond pas avec un statut 2xx, le contenu est enregistré en attente (`pending`) pour une revue manuelle.
- **Core → Graph** : Core synchronise dans Neo4j la création, la modification et la suppression des écoles et entreprises, ainsi que leurs moyennes après recalcul.
- **Core → API Recherche d'entreprises** (`recherche-entreprises.api.gouv.fr`) : utilisée par `GET /companies/external-search`.
- **Core, Authentication → Brevo** : envoi d'emails transactionnels, désactivé par défaut (voir [Emails (Brevo)](#emails-brevo--désactivés-par-défaut)).

---

## Authentification

- Les comptes sont gérés par **Firebase Authentication**. Chaque utilisateur a un document dans la collection Firestore `users`, qui contient notamment son rôle.
- Le service Authentication fournit l'inscription et la connexion, et renvoie un token Firebase (`token`) et un `refreshToken`.
- Les endpoints protégés attendent le header :

  ```
  Authorization: Bearer <token>
  ```

- Chaque service vérifie le token lui-même avec le SDK Firebase Admin, puis lit le rôle dans Firestore si besoin :

| Niveau | Condition | Erreur sinon |
|---|---|---|
| Token | Token Firebase valide | 401 |
| Utilisateur inscrit | Rôle `user` ou `admin` | 403 |
| Admin | Rôle `admin` | 403 |

Rôles existants : `user`, `admin`, `anonymous` (compte créé par `POST /users/anonymous`), `banned`.

Un compte `banned` est refusé sur toutes les routes qui demandent un token, ainsi qu'à la connexion et au refresh. La réponse est une 403 avec le corps `{ "code": "ACCOUNT_BANNED" }`, que le frontend utilise pour déconnecter l'utilisateur.

---

## Prérequis

- Java 21
- Maven (la CI utilise Maven 3.9 ; le projet n'a pas de wrapper `mvnw`)
- [Docker](https://www.docker.com/) et Docker Compose

---

## Installation

### Credentials Firebase

Demande les credentials Firebase à l'équipe et place le fichier `firebase-service-account.json` dans :

```
Authentication/src/main/resources/
Graph/src/main/resources/
Core/src/main/resources/
Moderation/src/main/resources/
```

Ce fichier est ignoré par git. Les 4 services ne démarrent pas sans lui.

### Clé Mistral (optionnelle)

La modération automatique n'est active qu'en profil dev, avec une clé Mistral fournie par la variable d'environnement `MISTRAL_API_KEY`. Exporte-la dans le terminal (ou la configuration de lancement de l'IDE) qui lance Moderation.

Sans clé, Moderation démarre quand même : tous les avis et messages passent alors en attente de revue manuelle. Voir [Moderation/README.md](./Moderation/README.md).

---

## Bases de données

Le `docker-compose.yml` à la **racine du dépôt** définit toute la stack (bases, services, frontend, nginx). Les commandes `docker compose` marchent depuis la racine ou n'importe quel sous-dossier. Les identifiants viennent du fichier `.env` à la racine (modèle : [.env.example](./.env.example)).

| Service compose | Rôle |
|---|---|
| `neo4j` | Neo4j pour Graph |
| `postgres` | PostgreSQL pour Core et Moderation (schéma créé par `init.sql` au premier démarrage) |
| `seed-postgres`, `seed-neo4j` | Injectent les données de `seed/` au démarrage, seulement si la base est vide |
| `postgres-test` | PostgreSQL pour les tests d'intégration de Core. Démarre seulement à la demande. |
| `authentication`, `graph`, `core`, `moderation` | Les 4 services construits en conteneurs |
| `frontend`, `nginx` | Le frontend (SSR) et le reverse proxy de la prod |

Tous les ports sont publiés sur `127.0.0.1` uniquement.

Pour le développement local, seules les bases tournent dans Docker. Les services se lancent avec `mvn quarkus:dev` (voir plus bas).

### Premier lancement : bases et données de test

```bash
chmod +x setup.sh
./setup.sh
```

Sous Windows (PowerShell) : `.\setup.ps1` à la place de `./setup.sh`.

Le script crée un `.env` de dev s'il n'existe pas, démarre PostgreSQL et Neo4j, puis attend que `seed-postgres` et `seed-neo4j` aient injecté les données de test.

Les services Quarkus utilisent les identifiants de dev de leurs `application.properties` : `compass` / `compass-admin` pour PostgreSQL, `neo4j` / `compass-admin` pour Neo4j. Si tu écris le `.env` toi-même, garde ces valeurs (`POSTGRES_USER`, `POSTGRES_PASSWORD`, `NEO4J_PASSWORD`), sinon `mvn quarkus:dev` ne pourra pas se connecter. Les mots de passe ne sont appliqués qu'à la création des volumes : pour les changer ensuite, il faut repartir de zéro.

### Données de test du back-office

`seed/seed_backoffice_test.sql` n'est pas lancé par `seed-postgres` : il s'exécute à la main. Il crée des avis, sujets et réponses du forum dans tous les états de modération (en attente IA, signalés, refusés par l'IA, refusés par un admin, publiés). Il est relançable : il supprime d'abord ses propres lignes.

```bash
docker exec -i postgres-compass psql -U compass -d compass < seed/seed_backoffice_test.sql
```

Sous Windows (PowerShell) :

```powershell
Get-Content seed\seed_backoffice_test.sql | docker exec -i postgres-compass psql -U compass -d compass
```

Les auteurs sont des uids fictifs : ils s'affichent « Anonymous » et ne peuvent pas être bannis. Pour tester le bannissement, passer l'uid d'un compte Firebase de test avec `-v ban_uid=<uid>` après `psql`. `seed/cleanup_backoffice_test.sql` supprime ces données.

### Lancements suivants

```bash
docker compose up -d neo4j postgres
```

### Tester toute la stack dans Docker

```bash
docker compose up -d
```

Les 4 services tournent alors en conteneurs sur les ports 8080 à 8083. Il faut les arrêter avant de lancer les services avec `mvn quarkus:dev`, sinon ils ne pourront pas démarrer :

```bash
docker compose stop authentication graph core moderation frontend nginx
```

### Repartir de zéro

Supprime les conteneurs **et les données** des bases, puis les recrée :

```bash
docker compose down -v
./setup.sh
```

### Mettre à jour une base existante

`init.sql` ne s'exécute qu'à la création du volume. Quand il change, les bases existantes sont mises à jour avec les scripts de `scripts/`, sans perte de données :

| Script | Ajoute |
|---|---|
| `migrate-admin-decision.sql` | Colonnes `pending_since` et `admin_decision_at` sur `reviews` et `forum_messages` |

```bash
docker exec -i postgres-compass psql -U compass -d compass < scripts/migrate-admin-decision.sql
```

Les scripts sont relançables (`ADD COLUMN IF NOT EXISTS`). À exécuter avant de déployer la version de Core qui utilise ces colonnes : Hibernate est en mode `validate` et Core ne démarre pas si une colonne manque.

### Connexions

| Base | Port | Base de données |
|---|---|---|
| PostgreSQL | 5432 | `compass` |
| PostgreSQL (tests) | 5434 | `compass_test` |
| Neo4j (interface web) | 7474 | — |
| Neo4j (bolt) | 7687 | — |

---

## Lancer les services

Chaque service se lance depuis son propre dossier (le chemin du fichier Firebase est relatif à ce dossier), dans un terminal séparé :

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

`-Ddebug` fixe le port de debug, pour pouvoir lancer les 4 services en même temps.

Avec IntelliJ, les configurations `.run/` (Authentication, Graph, Core, Moderation) lancent les mêmes commandes avec les mêmes ports de debug.

| Service | URL | Swagger |
|---|---|---|
| Authentication | http://localhost:8080 | http://localhost:8080/swagger |
| Graph | http://localhost:8081 | http://localhost:8081/swagger |
| Core | http://localhost:8082 | http://localhost:8082/swagger |
| Moderation | http://localhost:8083 | http://localhost:8083/swagger |

Swagger documente les schémas de requête et de réponse de chaque endpoint.

---

## Configuration

Chaque service a sa configuration dans `src/main/resources/application.properties`.

Profils Quarkus :

| Profil | Quand |
|---|---|
| `dev` | `mvn quarkus:dev` |
| `test` | `mvn test` / `mvn verify` |
| `prod` | jar packagé (par exemple dans les conteneurs Docker) |

Les propriétés peuvent être surchargées par variables d'environnement (convention Quarkus), comme le fait `docker-compose.yml`.

### Variables d'environnement

| Variable | Service | Rôle |
|---|---|---|
| `MISTRAL_API_KEY` | Moderation | Clé de l'API Mistral, lue uniquement en profil dev. Optionnelle. |
| `FIREBASE_SERVICE_ACCOUNT_PATH` | Tous | Chemin du fichier `firebase-service-account.json` (utilisé par `docker-compose.yml`) |
| `QUARKUS_DATASOURCE_JDBC_URL` | Core, Moderation | URL JDBC PostgreSQL (utilisée par `docker-compose.yml`) |
| `QUARKUS_NEO4J_URI` | Graph | URI Neo4j (utilisée par `docker-compose.yml`) |
| `COMPASS_GRAPH_URL` | Core | URL de Graph (`http://localhost:8081` par défaut, `http://graph:8081` dans `docker-compose.yml`) |
| `COMPASS_MODERATION_URL` | Core | URL de Moderation (`http://localhost:8083` par défaut, `http://moderation:8083` dans `docker-compose.yml`) |
| `MAIL_ENABLED` | Core, Authentication | `true` pour envoyer réellement les emails. `false` par défaut. |
| `BREVO_API_KEY` | Core, Authentication | Clé de l'API Brevo. Optionnelle. |
| `MAIL_SENDER_EMAIL` | Core, Authentication | Adresse expéditrice du site, validée dans Brevo. Optionnelle. |
| `MAIL_SENDER_NAME` | Core, Authentication | Nom de l'expéditeur (`Compass` par défaut) |
| `MAIL_TEST_RECIPIENT` | Core, Authentication | Si définie, tous les emails partent vers cette adresse au lieu du vrai destinataire. Optionnelle. |
| `SITE_URL` | Core, Authentication | URL du site passée aux templates (`http://localhost:4200` par défaut) |
| `BREVO_TEMPLATE_FORUM_REPLY` | Core | Identifiant du template « nouveau message dans votre thread ». Optionnel. |
| `BREVO_TEMPLATE_MESSAGE_PENDING` | Core | Identifiant du template « message en attente après signalements ». Optionnel. |
| `BREVO_TEMPLATE_ACCOUNT_BANNED` | Authentication | Identifiant du template « compte exclu ». Optionnel. |

En local avec `mvn quarkus:dev`, seule `MISTRAL_API_KEY` est utile (et les variables Brevo pour tester les emails) : les autres valeurs par défaut pointent déjà vers `localhost`.

### Modération Mistral : dev uniquement

| Propriété | Valeur |
|---|---|
| `mistral.enabled` | `false` par défaut, `true` sous `%dev` |
| `mistral.api.key` | Définie seulement sous `%dev`, à partir de `MISTRAL_API_KEY` |

Hors profil dev, ou sans clé, Moderation n'appelle pas Mistral et répond `503`. Core met alors le contenu en attente (`pending`) avec la raison « Modération automatique indisponible, revue manuelle nécessaire. ».

### Emails (Brevo) : désactivés par défaut

Core et Authentication envoient des emails avec l'API transactionnelle de Brevo (`POST https://api.brevo.com/v3/smtp/email`). Les templates sont créés dans Brevo ; le backend ne passe que leur identifiant et leurs paramètres.

| Déclencheur | Service | Destinataire |
|---|---|---|
| Un message visible est posté dans un thread par quelqu'un d'autre que son auteur | Core | Auteur du thread |
| Un message passe de `visible` à `pending` après 3 signalements distincts | Core | Auteur du message |
| Un compte est banni (`PATCH /users/{uid}/ban`) alors qu'il ne l'était pas déjà | Authentication | Utilisateur banni |

| Propriété | Valeur |
|---|---|
| `mail.enabled` | `false` par défaut : aucun email n'est envoyé. À passer à `true` explicitement (`MAIL_ENABLED=true`). |
| `mail.brevo.api-key`, `mail.sender.email`, `mail.template.*` | Optionnelles. Si l'une manque, l'email est ignoré et un avertissement est journalisé. |
| `mail.test-recipient` | Optionnelle. Redirige tous les emails vers une seule adresse, pour tester sans écrire aux vrais utilisateurs. |
| `mail.brevo.sandbox` | `false` par défaut. À `true` (`MAIL_BREVO_SANDBOX=true`), Brevo valide la requête sans envoyer d'email (mode sandbox, header `X-Sib-Sandbox: drop`). |
| `mail.brevo.url` | URL de l'API Brevo. Surchargeable (`MAIL_BREVO_URL`) pour simuler une panne. |

Les services démarrent sans aucune variable Brevo définie. Un échec d'envoi (Brevo indisponible, erreur réseau, réponse en erreur) est journalisé et ne bloque jamais l'action principale. Dans Core, l'email part après la validation de la transaction. Les logs ne contiennent ni la clé API ni les adresses email, seulement l'uid du destinataire.

---

## Tests

Depuis ce dossier, tests unitaires de tous les services :

```bash
mvn test
```

Pour un seul service :

```bash
mvn test -pl Core
```

Les tests `@QuarkusTest` démarrent sur le port 8081. Si Graph tourne déjà en `quarkus:dev`, ajouter `-Dquarkus.http.test-port=0` pour prendre un port libre.

Les tests d'intégration de Core ont besoin de la base de test, à démarrer avant :

```bash
docker compose up -d postgres-test
```

| Service | Tests |
|---|---|
| Authentication | Unitaires (Mockito) et `@QuarkusTest` avec services mockés |
| Graph | Unitaires (Mockito) et `@QuarkusTest` avec services mockés |
| Core | Unitaires (Mockito) et tests d'intégration `*IT` (voir [Core/README.md](./Core/README.md#tests)) |
| Moderation | Aucun |

---

## CI et conventions

### CI GitLab

`.gitlab-ci.yml` (racine du dépôt) se lance sur les merge requests, les branches `main` et `qa`, et à la demande :

| Job | Ce qu'il fait |
|---|---|
| `backend-build` | `mvn clean package -DskipTests` dans `backend/` |
| `front-build` | `npm ci` puis `npm run build` dans `frontend/` |
| `mr-title-check` | Vérifie le titre de la MR (non bloquant) |

### Format des titres de MR et des commits

```
<type>(<scope>): <description>
```

- `type` : `feat`, `fix`, `chore`, `hotfix`
- `scope` : `*`, `front`, `back`, `db`, `tests`, `ci`

Exemple : `feat(back): forum moderation`

### Conventions de code

- Code, noms de classes, de méthodes et de variables en anglais.
- Un package par couche dans chaque service (`resource`, `service`, `repository`, `dto`, `entity`, `config`) ; dans Core, d'abord un package par domaine.
- Beans `@ApplicationScoped`, injection par champ avec `@Inject`.
- Configuration lue avec `@ConfigProperty` sur un champ.
- DTO en `record` ou avec Lombok.
- Erreurs HTTP avec `WebApplicationException(message, status)`.

---

## Déploiement

Le déploiement est géré à part, sur une autre branche. Il n'est pas décrit ici.
