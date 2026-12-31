# Authentication

User account management: registration, login, anonymous accounts, account profile and banning.

← [Back to the backend README](../README.md)

---

## At a glance

| | |
|---|---|
| Port | 8080 (debug 5005) |
| Swagger | http://localhost:8080/swagger |
| Storage | Firebase Authentication + Firestore `users` collection |
| Start | `cd Authentication && mvn quarkus:dev -Ddebug=5005` |

---

## How it works

- Accounts are created in **Firebase Authentication** with the Firebase Admin SDK.
- For each account, a `users/{uid}` document is written in Firestore with `uid`, `email`, `displayName`, `role`, `profilePicture` and the profile fields `description`, `birthDate`, `gender` and `currentJobPosition` (`null` at creation).
- Login, anonymous account creation and token renewal go through the Firebase Authentication REST API (`identitytoolkit.googleapis.com`, `securetoken.googleapis.com`).
- Login returns `token`, `refreshToken`, `uid`, `email`, `displayName` and `role`. Send the `token` to the other services in the `Authorization: Bearer <token>` header.

### Profile picture

Changed with `PUT /users/me` (`profilePicture` field), stored in Firestore only. A missing or `null` field is left unchanged, an empty string `""` removes the picture. An invalid value returns a 400.

- Format: data URL `data:image/<type>;base64,<data>`, type `jpeg`, `png` or `webp`.
- Size: 200 KB maximum once decoded. The frontend resizes the image before sending it.
- The content must match the declared type (the file signature is checked).

### Profile fields

Changed with `PUT /users/me`, stored in Firestore only. All are optional: a missing or `null` field is left unchanged, an empty string `""` clears it. An invalid value returns a 400.

| Field | Format |
|---|---|
| `description` | Free text, 500 characters maximum |
| `birthDate` | Date `YYYY-MM-DD`, not in the future |
| `gender` | `homme`, `femme` or `autre` |
| `currentJobPosition` | Free text, 50 characters maximum |

### Roles

| Role | Given by |
|---|---|
| `user` | `POST /users/register`, `POST /users/convert`, `PATCH /users/{uid}/unban` |
| `anonymous` | `POST /users/anonymous` |
| `banned` | `PATCH /users/{uid}/ban` (refused on your own account and on an `admin` account) |
| `admin` | No endpoint: set directly in Firestore |

### Banned accounts

A `banned` account cannot do anything. `POST /users/login`, `POST /users/refresh` and every route that requires a token answer 403 with the body `{ "code": "ACCOUNT_BANNED" }`. Core applies the same rule on its own routes.

| Case | Response |
|---|---|
| An admin bans their own account | 400 |
| An admin bans an `admin` account | 409 |

### Ban email

`PATCH /users/{uid}/ban` sends an email to the user with Brevo (`client/BrevoClient`, template `mail.template.account-banned`), only if their role was not already `banned` and their account has an email address (anonymous accounts have none). Sending is disabled by default (`mail.enabled=false`). A sending failure is logged and does not prevent the ban. Environment variables: see the [backend README](../README.md#emails-brevo-disabled-by-default).

---

## Endpoints

Request and response schemas: see Swagger (`/swagger`).

| Method | Path | Auth required | Description |
|---|---|---|---|
| POST | `/users/register` | None | Creates an account (email, password, display name) with the `user` role |
| POST | `/users/login` | None | Email / password login, returns the tokens |
| POST | `/users/anonymous` | None | Creates an anonymous account (`anonymous` role) and returns the tokens |
| POST | `/users/refresh` | None | Returns a new token from the `refreshToken` |
| POST | `/users/reset-password` | None | Body `{ "email" }`. Firebase sends the reset email. Returns 204 even if the address has no account |
| POST | `/users/convert` | Token | Turns the current anonymous account into a `user` account (email, password) |
| GET | `/users/me` | Token | Returns the current account |
| PUT | `/users/me` | Token | Updates the current account (display name, email, password, [profile picture](#profile-picture), [profile fields](#profile-fields)) |
| DELETE | `/users/me` | Token | Deletes the Firebase account and the Firestore document |
| GET | `/users/banned` | Admin | List of banned accounts (uid, email, display name, picture) |
| PATCH | `/users/{uid}/ban` | Admin | Sets the user's role to `banned` |
| PATCH | `/users/{uid}/unban` | Admin | Sets the user's role back to `user` |

---

## Configuration

`src/main/resources/application.properties`:

| Property | Role |
|---|---|
| `quarkus.http.port` | HTTP port (8080) |
| `firebase.service-account-path` | Path of `firebase-service-account.json` |
| `firebase.api-key` | Key of the Firebase Authentication REST API |
| `mail.*` | Ban email with Brevo, disabled by default (see [Ban email](#ban-email)) |

---

## Tests

```bash
mvn test -pl Authentication
```

Run from `backend/`.

- `UserServiceTest`: unit tests (Mockito).
- `UserResourceTest`: `@QuarkusTest` on the endpoints, with `UserService` mocked. Needs the Firebase credentials.
