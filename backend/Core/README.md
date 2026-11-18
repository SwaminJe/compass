# Core

Données métier de Compass dans PostgreSQL : écoles, entreprises, avis, forum, likes, profils et recherche.

← [Retour au README du backend](../README.md)

---

## En bref

| | |
|---|---|
| Port | 8082 (debug 5007) |
| Swagger | http://localhost:8082/swagger |
| Stockage | PostgreSQL (`jdbc:postgresql://localhost:5432/compass`) |
| Lancement | `cd Core && mvn quarkus:dev -Ddebug=5007` |

PostgreSQL se lance avec `docker compose up -d postgres` depuis `backend/` (voir le [README du backend](../README.md#bases-de-données)). Le schéma est créé par `backend/init.sql`. Hibernate est en mode `validate` : il vérifie le schéma au démarrage mais ne le crée pas.

---

## Organisation du code

Un package par domaine dans `fr.compass.core`, chacun découpé en `dto`, `entity`, `repository`, `resource`, `service` :

| Package | Contenu |
|---|---|
| `company` | Entreprises, recherche d'entreprises externe |
| `school` | Écoles |
| `review` | Avis (école et stage), signalements, client de modération (`review/client/ModerationClient`) |
| `forum` | Threads et messages du forum |
| `mail` | Client Brevo et envoi des emails du forum |
| `like` | Écoles et entreprises likées |
| `search` | Recherche multicritère |
| `user` | Profils |
| `config` | Firebase, vérification des tokens et des rôles |

---

## Endpoints

Schémas de requête et de réponse : voir Swagger (`/swagger`). Le token s'obtient avec `POST /users/login` du service [Authentication](../Authentication/README.md).

Niveaux d'auth (détail dans le [README du backend](../README.md#authentification)) :

- **Token** : token Firebase valide.
- **Inscrit** : rôle `user` ou `admin`.
- **Admin** : rôle `admin`.
- **Propriétaire** : token dont l'uid est celui du chemin.
- **Propriétaire ou admin** : auteur du contenu, ou rôle `admin`.

### Profil

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/profile/{uid}` | Optionnelle | Profil d'un utilisateur : nom affiché, photo de profil (`profilePicture`, lue dans Firestore), champs de profil (`description`, `birthDate`, `gender`, `currentJobPosition`, lus dans Firestore et visibles par tous), écoles, entreprises, avis, messages. Sans token ou avec le token d'un autre utilisateur, profil public : seulement les avis publiés et les messages visibles non anonymes, `status` à `null`. Avec le token du propriétaire, profil complet avec les statuts. |
| PATCH | `/profile/{uid}/reviews/{reviewId}` | Propriétaire | Inverse le statut anonyme d'un avis |
| DELETE | `/profile/{uid}/reviews/{reviewId}` | Propriétaire | Supprime un avis |
| PATCH | `/profile/{uid}/messages/{messageId}` | Propriétaire | Inverse le statut anonyme d'un message du forum |
| DELETE | `/profile/{uid}/messages/{messageId}` | Propriétaire | Supprime un message du forum |

### Écoles

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/schools/{id}/card` | Aucune | Card partielle (affichage dans le graphe) |
| GET | `/schools/{id}` | Aucune | Card complète (page détail) avec avis et forum |
| POST | `/schools` | Admin | Crée une école et la synchronise dans Graph |
| PATCH | `/schools/{id}` | Admin | Modifie une école et la synchronise dans Graph |
| DELETE | `/schools/{id}` | Admin | Supprime une école et la supprime de Graph |

### Entreprises

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/companies/{id}/card` | Aucune | Card partielle (affichage dans le graphe) |
| GET | `/companies/{id}` | Aucune | Card complète (page détail) avec avis et forum |
| GET | `/companies/external-search?q=...` | Aucune | Recherche d'entreprises dans l'API Recherche d'entreprises (`recherche-entreprises.api.gouv.fr`), 10 résultats |
| POST | `/companies` | Admin | Crée une entreprise et la synchronise dans Graph |
| PATCH | `/companies/{id}` | Admin | Modifie une entreprise et la synchronise dans Graph |
| DELETE | `/companies/{id}` | Admin | Supprime une entreprise et la supprime de Graph |

### Avis

Pagination : `page` (défaut `0`) et `size` (défaut `20`).

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/reviews/school/{schoolId}` | Aucune | Avis d'une école (paginé) |
| GET | `/reviews/company/{companyId}` | Aucune | Avis d'une entreprise (paginé) |
| GET | `/reviews/{id}` | Aucune | Un avis |
| POST | `/reviews/school` | Inscrit | Crée un avis d'école, modéré à la création |
| POST | `/reviews/internship` | Inscrit | Crée un avis de stage, modéré à la création |
| POST | `/reviews/{id}/report` | Inscrit | Signale un avis (`reason`) |
| PATCH | `/reviews/{id}` | Admin | Décision de modération : `status` = `published` ou `rejected`, `reason` optionnelle |
| GET | `/reviews/pending` | Admin | Avis en attente (paginé) |
| GET | `/reviews/rejected` | Admin | Avis rejetés (paginé) |
| GET | `/reviews/stats` | Admin | Statistiques de modération |

Statuts d'un avis : `pending`, `published`, `rejected`.

### Forum

Pagination : `page` (défaut `0`) et `size` (défaut `20`).

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/forum/school/{schoolId}/threads` | Aucune | Threads d'une école |
| GET | `/forum/company/{companyId}/threads` | Aucune | Threads d'une entreprise |
| POST | `/forum/threads` | Inscrit | Crée un thread (`schoolId` ou `companyId`) et son premier message, modérés à la création |
| PATCH | `/forum/threads/{id}` | Propriétaire ou admin | Modifie un thread |
| DELETE | `/forum/threads/{id}` | Propriétaire ou admin | Supprime un thread |
| GET | `/forum/threads/{threadId}/messages` | Aucune | Messages d'un thread |
| POST | `/forum/threads/{threadId}/messages` | Inscrit | Ajoute un message, modéré à la création |
| PATCH | `/forum/messages/{id}` | Propriétaire ou admin | Modifie un message |
| DELETE | `/forum/messages/{id}` | Propriétaire ou admin | Supprime un message. Le premier message d'un thread ne peut pas être supprimé (400) : il faut supprimer le thread. |
| POST | `/forum/messages/{id}/report` | Inscrit | Signale un message |
| PATCH | `/forum/messages/{id}/status` | Admin | Décision de modération : `status` = `visible` ou `rejected`, `reason` optionnelle |
| GET | `/forum/messages/pending` | Admin | Messages en attente (paginé) |
| GET | `/forum/messages/rejected` | Admin | Messages rejetés (paginé) |
| GET | `/forum/messages/stats` | Admin | Statistiques de modération |

Statuts d'un message : `pending`, `visible`, `hidden`, `rejected`. Statuts d'un thread : `pending`, `visible`, `hidden`, `rejected`.

### Likes

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/likes` | Inscrit | Like une école (`schoolId`) ou une entreprise (`companyId`) |
| GET | `/likes` | Inscrit | Likes de l'utilisateur courant |
| DELETE | `/likes/school/{schoolId}` | Inscrit | Retire le like d'une école |
| DELETE | `/likes/company/{companyId}` | Inscrit | Retire le like d'une entreprise |

### Recherche

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/search?page=0&size=20` | Aucune | Recherche d'écoles et d'entreprises. Corps : `name`, `cities`, `tags`, `type`, `ratings` (filtres sur les notes) |

---

## Modération

À la création d'un avis, d'un thread ou d'un message, Core envoie le texte au service [Moderation](../Moderation/README.md) (`POST http://localhost:8083/moderation/review` ou `/moderation/forum`) et fixe le statut selon la réponse :

| Réponse de Moderation | Avis | Thread / message | `aiDecision` (avis et messages) |
|---|---|---|---|
| `ok` | `published` | `visible` | `ok` |
| `rejete` | `rejected` | `rejected` | `rejete` |
| `incertain` | `pending` | `pending` | `incertain` |
| Statut HTTP ≥ 300 ou erreur réseau | `pending` | `pending` | `null` |

Dans les cas `rejete` et `incertain`, la raison donnée par Moderation est enregistrée comme raison de rejet. Si Moderation est indisponible, la raison enregistrée est « Modération automatique indisponible, revue manuelle nécessaire. ».

Hors profil dev, Moderation répond toujours `503` : tous les contenus passent alors en `pending` et attendent une décision d'un admin.

### Validation automatique

Avec `compass.moderation.auto-approve=true`, Core n'appelle pas Moderation et traite chaque création comme une réponse `ok` : les avis sont `published`, les threads et messages `visible`, avec `aiDecision` à `ok`.

| Environnement | Valeur par défaut | Activer / désactiver |
|---|---|---|
| Profil dev (`mvn quarkus:dev`) | `true` | `%dev.compass.moderation.auto-approve` dans `application.properties` |
| Docker | `false` | `MODERATION_AUTO_APPROVE=true` dans le `.env` à la racine |
| Tests | `false` | — |

Les signalements restent actifs : un message ou un avis signalé par 3 utilisateurs distincts repasse en `pending`. Les contenus validés automatiquement sont comptés comme validés par l'IA dans les statistiques de modération.

### Listes de modération

`/reviews/pending`, `/reviews/rejected`, `/forum/messages/pending` et `/forum/messages/rejected` renvoient, en plus du contenu et des signalements :

| Champ | Avis | Messages | Description |
|---|---|---|---|
| `authorId` | Oui | Oui | Uid de l'auteur, même pour un contenu anonyme (routes admin uniquement) |
| `authorBanned` | Oui | Oui | `true` si le rôle Firestore de l'auteur est `banned` |
| `aiDecision` | Oui | Oui | `ok`, `incertain`, `rejete` ou `null` : distingue un refus de l'IA d'un refus admin |
| `isFirst` | Non | Oui | `true` pour le premier message d'un thread (le sujet), `false` pour une réponse |

Les signalements d'un contenu sont supprimés quand il est publié, et conservés quand il est refusé : un contenu refusé avec des signalements l'a été après signalement.

### Statistiques de modération

`/reviews/stats` et `/forum/messages/stats` renvoient :

| Champ | Calcul |
|---|---|
| `averageDecisionTimeSeconds` | Moyenne de `ai_decision_at - created_at` : temps de décision de l'IA |
| `averageAdminDecisionTimeSeconds` | Moyenne de `admin_decision_at - pending_since` : temps de traitement admin |
| `aiValidatedCount`, `incertainValidatedCount`, `incertainTotalCount` | Nombre de contenus par décision de l'IA |

`pending_since` est rempli quand un contenu passe en `pending` (création en `incertain` ou sans réponse de Moderation, 3 signalements). `admin_decision_at` est rempli quand un admin décide d'un contenu qui était `pending`. Les bases créées avant ces colonnes se mettent à jour avec `scripts/migrate-admin-decision.sql` (voir le [README du backend](../README.md#mettre-à-jour-une-base-existante)).

### Comptes bannis

Toutes les routes qui demandent un token, y compris « Propriétaire ou admin », refusent un compte `banned` avec une 403 `{ "code": "ACCOUNT_BANNED" }` (`config/AuthService`).

---

## Appels vers les autres services

| Cible | Quand |
|---|---|
| Moderation (`localhost:8083`) | Création d'un avis, d'un thread ou d'un message |
| Graph (`localhost:8081`) | Création, modification, suppression d'une école ou entreprise (token de l'admin), et après recalcul des moyennes (`PATCH /{id}/stats`, avec le token de la requête en cours) |
| `recherche-entreprises.api.gouv.fr` | `GET /companies/external-search` |
| Brevo (`api.brevo.com`) | Emails du forum, si `mail.enabled=true` (voir [Emails](#emails)) |

Un échec de synchronisation vers Graph est écrit dans la sortie d'erreur et ne bloque pas la requête.

---

## Emails

Core envoie deux emails avec Brevo (`mail/client/BrevoClient`). Ils sont désactivés par défaut (`mail.enabled=false`). Voir le [README du backend](../README.md#emails-brevo--désactivés-par-défaut) pour les variables d'environnement.

| Déclencheur | Destinataire | Template |
|---|---|---|
| `POST /forum/threads/{threadId}/messages` crée un message `visible`, posté par quelqu'un d'autre que l'auteur du thread | Auteur du thread | `mail.template.forum-reply` |
| `POST /forum/messages/{id}/report` fait passer le message de `visible` à `pending` (3 signalements distincts) | Auteur du message | `mail.template.message-pending` |

- `ForumMessageService` déclenche un événement CDI ; `mail/service/ForumMailService` l'observe après la validation de la transaction (`TransactionPhase.AFTER_SUCCESS`). Aucun appel à Brevo ni à Firebase n'a lieu pendant la transaction.
- L'adresse et le nom du destinataire sont lus avec `FirebaseAuth.getUser(uid)`.
- Si le message est anonyme, le nom de son auteur est remplacé par « Un membre de Compass ». La raison des signalements n'est jamais envoyée.
- Un échec (Firebase, Brevo, réseau) est journalisé et ne change pas le résultat de la requête.

---

## Configuration

`src/main/resources/application.properties` :

| Propriété | Rôle |
|---|---|
| `quarkus.http.port` | Port HTTP (8082) |
| `quarkus.datasource.*` | Connexion PostgreSQL |
| `quarkus.hibernate-orm.database.generation` | `validate` |
| `firebase.service-account-path` | Chemin du fichier `firebase-service-account.json` |
| `mp.jwt.verify.issuer`, `mp.jwt.verify.publickey.location` | Lecture du token Firebase (transmis à Graph lors de la mise à jour des moyennes) |
| `mail.*` | Emails Brevo, désactivés par défaut (voir [Emails](#emails)). `src/test/resources/application.properties` fixe `mail.enabled=false`. |

---

## Tests

### Tests unitaires

```bash
mvn test -pl Core
```

À lancer depuis `backend/`. Tests Mockito dans `src/test/java/**/service/*Test.java`.

### Tests d'intégration

Les tests `*IT` (`CompanyResourceIT`, `SchoolResourceIT`, `ProfileResourceIT`) sont lancés par le plugin failsafe pendant `mvn verify`.

Prérequis :

- la base de test `postgres-test` sur le port 5434 :

  ```bash
  docker compose up -d postgres-test
  ```

- `firebase-service-account.json` dans `Core/src/main/resources/` ;
- un accès réseau à Firebase : les tests se connectent avec des comptes Firebase de test pour obtenir de vrais tokens.

Commande, depuis `backend/` :

```bash
mvn verify -pl Core
```

La configuration de test (`src/test/resources/application.properties`) recrée le schéma de `compass_test` à chaque lancement (`drop-and-create`) et charge `import-test.sql`.
