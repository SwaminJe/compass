# Core — API Profil

Base URL : `http://localhost:8082`

---

## Authentification

Les endpoints protégés nécessitent un token Firebase dans le header :

```
Authorization: Bearer <firebase_id_token>
```

Le token est récupéré après connexion via le service Auth (`POST /users/login`).

---

## Profil

### `GET /profile/{uid}`

Retourne le profil d'un utilisateur.

- **Sans token** ou **token d'un autre utilisateur** → profil public : écoles, stages, avis publiés non anonymes, messages visibles non anonymes. Les champs `status` et `rejectionReason` sont `null`.
- **Token du propriétaire** → profil complet : tout inclus (avis en attente, rejetés, anonymes, statuts).

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID de l'utilisateur |
| Authorization | string | header | Bearer token (optionnel) |

**Réponse `200`**

```json
{
  "schools": [
    {
      "schoolId": "uuid",
      "schoolName": "EPITA",
      "dateStart": "2021-09-01",
      "dateEnd": "2024-06-30"
    }
  ],
  "companies": [
    {
      "companyId": "uuid",
      "companyName": "Capgemini",
      "dateStart": "2023-04-01",
      "dateEnd": "2023-09-30"
    }
  ],
  "reviews": [
    {
      "id": "uuid",
      "type": "school | internship",
      "entityName": "EPITA",
      "dateStart": "2021-09-01",
      "dateEnd": "2024-06-30",
      "ratingGlobal": 4.5,
      "content": "...",
      "anonymous": false,
      "status": "published | pending | rejected | null",
      "rejectionReason": "... | null"
    }
  ],
  "messages": [
    {
      "id": "uuid",
      "content": "...",
      "threadTitle": "Comment se passe la sélection ?",
      "entityName": "EPITA",
      "anonymous": false,
      "status": "visible | pending | hidden | null",
      "createdAt": "2024-01-10T10:00:00"
    }
  ]
}
```

---

### `PATCH /profile/{uid}/reviews/{reviewId}`

Inverse le statut anonyme d'un avis (`true` → `false` ou `false` → `true`).

**Authentification requise — propriétaire uniquement**

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| reviewId | uuid | path | ID de l'avis |
| Authorization | string | header | Bearer token |

**Réponses**

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Avis introuvable |

---

### `DELETE /profile/{uid}/reviews/{reviewId}`

Supprime un avis. La suppression est en cascade sur `school_review` ou `internship_review`.

**Authentification requise — propriétaire uniquement**

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| reviewId | uuid | path | ID de l'avis |
| Authorization | string | header | Bearer token |

**Réponses**

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Avis introuvable |

---

### `PATCH /profile/{uid}/messages/{messageId}`

Inverse le statut anonyme d'un message forum.

**Authentification requise — propriétaire uniquement**

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| messageId | uuid | path | ID du message |
| Authorization | string | header | Bearer token |

**Réponses**

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Message introuvable |

---

### `DELETE /profile/{uid}/messages/{messageId}`

Supprime un message forum. Si le message est le premier du thread (`is_first = true`), le thread entier est supprimé.

**Authentification requise — propriétaire uniquement**

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| messageId | uuid | path | ID du message |
| Authorization | string | header | Bearer token |

**Réponses**

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Message introuvable |