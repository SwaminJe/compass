# Authentication

Gestion des comptes utilisateurs : inscription, connexion, comptes anonymes, profil du compte et bannissement.

← [Retour au README du backend](../README.md)

---

## En bref

| | |
|---|---|
| Port | 8080 (debug 5005) |
| Swagger | http://localhost:8080/swagger |
| Stockage | Firebase Authentication + collection Firestore `users` |
| Lancement | `cd Authentication && mvn quarkus:dev -Ddebug=5005` |

---

## Fonctionnement

- Les comptes sont créés dans **Firebase Authentication** avec le SDK Firebase Admin.
- Pour chaque compte, un document `users/{uid}` est écrit dans Firestore avec `uid`, `email`, `displayName` et `role`.
- La connexion, la création de compte anonyme et le renouvellement de token passent par l'API REST de Firebase Authentication (`identitytoolkit.googleapis.com`, `securetoken.googleapis.com`).
- La connexion renvoie `token`, `refreshToken`, `uid`, `email`, `displayName` et `role`. Le `token` est à envoyer aux autres services dans le header `Authorization: Bearer <token>`.

### Rôles

| Rôle | Attribué par |
|---|---|
| `user` | `POST /users/register`, `POST /users/convert`, `PATCH /users/{uid}/unban` |
| `anonymous` | `POST /users/anonymous` |
| `banned` | `PATCH /users/{uid}/ban` |
| `admin` | Aucun endpoint : se définit directement dans Firestore |

---

## Endpoints

Schémas de requête et de réponse : voir Swagger (`/swagger`).

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/users/register` | Aucune | Crée un compte (email, mot de passe, nom affiché) avec le rôle `user` |
| POST | `/users/login` | Aucune | Connexion email / mot de passe, renvoie les tokens |
| POST | `/users/anonymous` | Aucune | Crée un compte anonyme (rôle `anonymous`) et renvoie les tokens |
| POST | `/users/refresh` | Aucune | Renvoie un nouveau token à partir du `refreshToken` |
| POST | `/users/convert` | Token | Transforme le compte anonyme courant en compte `user` (email, mot de passe) |
| GET | `/users/me` | Token | Renvoie le compte courant |
| PUT | `/users/me` | Token | Modifie le compte courant (nom affiché, email, mot de passe) |
| DELETE | `/users/me` | Token | Supprime le compte Firebase et le document Firestore |
| PATCH | `/users/{uid}/ban` | Admin | Passe le rôle de l'utilisateur à `banned` |
| PATCH | `/users/{uid}/unban` | Admin | Repasse le rôle de l'utilisateur à `user` |

---

## Configuration

`src/main/resources/application.properties` :

| Propriété | Rôle |
|---|---|
| `quarkus.http.port` | Port HTTP (8080) |
| `firebase.service-account-path` | Chemin du fichier `firebase-service-account.json` |
| `firebase.api-key` | Clé de l'API REST Firebase Authentication |

---

## Tests

```bash
mvn test -pl Authentication
```

À lancer depuis `backend/`.

- `UserServiceTest` : tests unitaires (Mockito).
- `UserResourceTest` : `@QuarkusTest` sur les endpoints, avec `UserService` mocké.
