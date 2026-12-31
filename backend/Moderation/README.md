# Moderation

Automatic moderation of reviews and forum messages with the Mistral API. Mistral is called **in the dev profile only**.

← [Back to the backend README](../README.md)

---

## At a glance

| | |
|---|---|
| Port | 8083 (debug 5008) |
| Swagger | http://localhost:8083/swagger |
| Called by | Core, when a review, thread or message is created |
| External dependency | Mistral API (`https://api.mistral.ai/v1/chat/completions`, model `mistral-medium-latest`), in dev only |
| Start | `cd Moderation && mvn quarkus:dev -Ddebug=5008` |

---

## How it works

The service builds a prompt (moderation rules and examples, one prompt for reviews and one for the forum) with the name of the school or company and the received text, sends it to Mistral and returns the classification:

| `category` | Meaning |
|---|---|
| `ok` | The content follows the rules |
| `incertain` | Doubt: human review needed |
| `rejete` | Clear violation of a rule |

`reason` holds a short explanation, which can be shown to the author.

What Core does with the answer (statuses, fallback): see [Core/README.md](../Core/README.md#moderation).

---

## Endpoints

Request and response schemas: see Swagger (`/swagger`).

| Method | Path | Auth required | Description |
|---|---|---|---|
| POST | `/moderation/review` | **None** | Moderates a review. Body: `schoolOrCompany`, `review`. Response: `category`, `reason` |
| POST | `/moderation/forum` | **None** | Moderates a thread or message. Body: `schoolOrCompany`, `message`. Response: `category`, `reason` |

| Code | Case |
|---|---|
| 200 | Classification returned |
| 400 | Empty or missing field |
| 502 | Mistral API error or unreadable response |
| 503 | Moderation disabled (outside the dev profile, or no key) |

---

## Mistral: dev only

Mistral is only called in the dev profile (`mvn quarkus:dev`). Configuration in `src/main/resources/application.properties`:

```properties
mistral.enabled=false
%dev.mistral.enabled=true
%dev.mistral.api.key=${MISTRAL_API_KEY:}
```

| Situation | Behaviour |
|---|---|
| Dev profile, `MISTRAL_API_KEY` set | Mistral is called |
| Dev profile, `MISTRAL_API_KEY` missing | The service starts, every request returns `503` |
| Other profile (`prod`, `test`) | Mistral is not called, every request returns `503` |

On a `503`, Core saves the content as `pending`: it waits for an admin decision.

Core also has its own auto-approval, **on by default in dev**, which skips this service entirely. To send local content to Mistral, turn it off as described in the [backend README](../README.md#moderation-and-auto-approval).

Each moderated request consumes Mistral quota.

---

## Configuration

| Property | Role |
|---|---|
| `quarkus.http.port` | HTTP port (8083) |
| `mistral.enabled` | Enables the Mistral call (`true` under `%dev` only) |
| `mistral.api.key` | Mistral key, defined under `%dev` only from `MISTRAL_API_KEY` |
| `firebase.service-account-path` | Path of `firebase-service-account.json` (required at startup) |

---

## Tests

This service has no tests.
