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
- Pour chaque compte, un document `users/{uid}` est écrit dans Firestore avec `uid`, `email`, `displayName`, `role`, `profilePicture` et les champs de profil `description`, `birthDate`, `gender` et `currentJobPosition` (à `null` à la création).
- La connexion, la création de compte anonyme et le renouvellement de token passent par l'API REST de Firebase Authentication (`identitytoolkit.googleapis.com`, `securetoken.googleapis.com`).
- La connexion renvoie `token`, `refreshToken`, `uid`, `email`, `displayName` et `role`. Le `token` est à envoyer aux autres services dans le header `Authorization: Bearer <token>`.

### Photo de profil

Modifiable avec `PUT /users/me` (champ `profilePicture`), stockée uniquement dans Firestore. Un champ absent ou `null` n'est pas modifié, une chaîne vide `""` supprime la photo. Une valeur invalide renvoie une 400.

- Format : data URL `data:image/<type>;base64,<données>`, type `jpeg`, `png` ou `webp`.
- Taille : 200 Ko max une fois décodée. L'image est à redimensionner côté frontend avant l'envoi.
- Le contenu doit correspondre au type annoncé (signature du fichier vérifiée).

### Champs de profil

Modifiables avec `PUT /users/me`, stockés uniquement dans Firestore. Tous sont facultatifs : un champ absent ou `null` n'est pas modifié, une chaîne vide `""` l'efface. Une valeur invalide renvoie une 400.

| Champ | Format |
|---|---|
| `description` | Texte libre, 500 caractères max |
| `birthDate` | Date `YYYY-MM-DD`, pas dans le futur |
| `gender` | `homme`, `femme` ou `autre` |
| `currentJobPosition` | Texte libre, 50 caractères max |

### Rôles

| Rôle | Attribué par |
|---|---|
| `user` | `POST /users/register`, `POST /users/convert`, `PATCH /users/{uid}/unban` |
| `anonymous` | `POST /users/anonymous` |
| `banned` | `PATCH /users/{uid}/ban` (refusé sur son propre compte et sur un compte `admin`) |
| `admin` | Aucun endpoint : se définit directement dans Firestore |

### Comptes bannis

Un compte `banned` ne peut plus rien faire. `POST /users/login`, `POST /users/refresh` et toutes les routes qui demandent un token répondent 403 avec le corps `{ "code": "ACCOUNT_BANNED" }`. Core applique la même règle sur ses propres routes.

| Cas | Réponse |
|---|---|
| Un admin bannit son propre compte | 400 |
| Un admin bannit un compte `admin` | 409 |

### Email de bannissement

`PATCH /users/{uid}/ban` envoie un email à l'utilisateur avec Brevo (`client/BrevoClient`, template `mail.template.account-banned`), seulement si son rôle n'était pas déjà `banned` et si son compte a une adresse email (les comptes anonymes n'en ont pas). L'envoi est désactivé par défaut (`mail.enabled=false`). Un échec d'envoi est journalisé et n'empêche pas le bannissement. Variables d'environnement : voir le [README du backend](../README.md#emails-brevo--désactivés-par-défaut).

---

## Endpoints

Schémas de requête et de réponse : voir Swagger (`/swagger`).

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/users/register` | Aucune | Crée un compte (email, mot de passe, nom affiché) avec le rôle `user` |
| POST | `/users/login` | Aucune | Connexion email / mot de passe, renvoie les tokens |
| POST | `/users/anonymous` | Aucune | Crée un compte anonyme (rôle `anonymous`) et renvoie les tokens |
| POST | `/users/refresh` | Aucune | Renvoie un nouveau token à partir du `refreshToken` |
| POST | `/users/reset-password` | Aucune | Body `{ "email" }`. Firebase envoie l'email de réinitialisation. Renvoie 204 même si l'adresse n'a pas de compte |
| POST | `/users/convert` | Token | Transforme le compte anonyme courant en compte `user` (email, mot de passe) |
| GET | `/users/me` | Token | Renvoie le compte courant |
| PUT | `/users/me` | Token | Modifie le compte courant (nom affiché, email, mot de passe, [photo de profil](#photo-de-profil), [champs de profil](#champs-de-profil)) |
| DELETE | `/users/me` | Token | Supprime le compte Firebase et le document Firestore |
| GET | `/users/banned` | Admin | Liste des comptes bannis (uid, email, nom affiché, photo) |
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
| `mail.*` | Email de bannissement avec Brevo, désactivé par défaut (voir [Email de bannissement](#email-de-bannissement)) |

---

## Tests

```bash
mvn test -pl Authentication
```

À lancer depuis `backend/`.

- `UserServiceTest` : tests unitaires (Mockito).
- `UserResourceTest` : `@QuarkusTest` sur les endpoints, avec `UserService` mocké.
