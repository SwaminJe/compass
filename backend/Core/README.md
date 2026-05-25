# Core — API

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

- **Sans token** ou **token d'un autre utilisateur** → profil public : écoles, stages, avis publiés, messages visibles. Les champs `status` et `rejectionReason` sont `null`. Les contenus anonymes sont masqués.
- **Token du propriétaire** → profil complet : tout inclus (avis en attente, rejetés, anonymes, statuts).

**Paramètres**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID de l'utilisateur |
| Authorization | string | header | Bearer token (optionnel) |

**Réponse `200`**

```json
{
  "uid": "string",
  "displayName": "string",
  "schools": [
    {
      "schoolId": "uuid",
      "schoolName": "EPITA",
      "description": "...",
      "domains": ["Informatique", "IA"],
      "dateStart": "2021-09-01",
      "dateEnd": "2024-06-30"
    }
  ],
  "companies": [
    {
      "companyId": "uuid",
      "companyName": "Capgemini",
      "description": "...",
      "sector": "Conseil & IT",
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

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| reviewId | uuid | path | ID de l'avis |
| Authorization | string | header | Bearer token |

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Avis introuvable |

---

### `DELETE /profile/{uid}/reviews/{reviewId}`

Supprime un avis. La suppression est en cascade sur `school_review` ou `internship_review`.

**Authentification requise — propriétaire uniquement**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| reviewId | uuid | path | ID de l'avis |
| Authorization | string | header | Bearer token |

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Avis introuvable |

---

### `PATCH /profile/{uid}/messages/{messageId}`

Inverse le statut anonyme d'un message forum.

**Authentification requise — propriétaire uniquement**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| messageId | uuid | path | ID du message |
| Authorization | string | header | Bearer token |

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Message introuvable |

---

### `DELETE /profile/{uid}/messages/{messageId}`

Supprime un message forum. Si le message est le premier du thread (`is_first = true`), le thread entier est supprimé.

**Authentification requise — propriétaire uniquement**

| Nom | Type | Emplacement | Description |
|-----|------|-------------|-------------|
| uid | string | path | Firebase UID du propriétaire |
| messageId | uuid | path | ID du message |
| Authorization | string | header | Bearer token |

| Code | Description |
|------|-------------|
| 204 | Succès |
| 403 | Token absent ou uid différent du propriétaire |
| 404 | Message introuvable |

---

## Écoles

### `GET /schools/{id}/card`

Retourne la card partielle d'une école — pour l'affichage dans le graphe.

**Réponse `200`**

```json
{
  "id": "uuid",
  "name": "EPITA",
  "city": "Paris",
  "domains": ["Informatique", "IA", "Cybersécurité"],
  "keyPoints": ["Pédagogie par projets", "Fort réseau"],
  "description": "...",
  "ratingAvg": 4.0,
  "reviewCount": 3
}
```

| Code | Description |
|------|-------------|
| 200 | Succès |
| 404 | École introuvable |

---

### `GET /schools/{id}`

Retourne la card complète d'une école — pour la page détail.

**Réponse `200`**

```json
{
  "id": "uuid",
  "name": "EPITA",
  "city": "Paris",
  "domains": ["Informatique", "IA", "Cybersécurité"],
  "keyPoints": ["Pédagogie par projets", "Fort réseau"],
  "description": "...",
  "ratingAvg": 4.0,
  "reviewCount": 3,
  "ratingCourses": 4.0,
  "ratingJobMarket": 4.5,
  "ratingTeaching": 3.8,
  "ratingWorkload": 2.7,
  "ratingFaculty": 4.0,
  "reviews": [
    {
      "id": "uuid",
      "userId": "string | null",
      "displayName": "Prénom Nom | Anonyme | null",
      "program": "Ingénierie Informatique",
      "ratingGlobal": 4.5,
      "content": "..."
    }
  ],
  "forum": [
    {
      "id": "uuid",
      "userId": "string",
      "displayName": "Prénom Nom | null",
      "title": "Comment se passe la sélection ?",
      "messageCount": 3
    }
  ]
}
```

| Code | Description |
|------|-------------|
| 200 | Succès |
| 404 | École introuvable |

---

## Entreprises

### `GET /companies/{id}/card`

Retourne la card partielle d'une entreprise — pour l'affichage dans le graphe.

**Réponse `200`**

```json
{
  "id": "uuid",
  "name": "Capgemini",
  "city": "Paris",
  "sector": "Conseil & IT",
  "keyPoints": ["Leader mondial", "Présence internationale"],
  "description": "...",
  "ratingAvg": 3.95,
  "reviewCount": 11
}
```

| Code | Description |
|------|-------------|
| 200 | Succès |
| 404 | Entreprise introuvable |

---

### `GET /companies/{id}`

Retourne la card complète d'une entreprise — pour la page détail.

**Réponse `200`**

```json
{
  "id": "uuid",
  "name": "Capgemini",
  "city": "Paris",
  "sector": "Conseil & IT",
  "keyPoints": ["Leader mondial", "Présence internationale"],
  "description": "...",
  "ratingAvg": 3.95,
  "reviewCount": 11,
  "ratingAtmosphere": 4.2,
  "ratingSupervision": 3.9,
  "ratingTasks": 3.9,
  "reviews": [
    {
      "id": "uuid",
      "userId": "string | null",
      "displayName": "Prénom Nom | Anonyme | null",
      "position": "Data Engineer",
      "type": "stage | alternance",
      "ratingGlobal": 4.0,
      "content": "..."
    }
  ],
  "forum": [
    {
      "id": "uuid",
      "userId": "string",
      "displayName": "Prénom Nom | null",
      "title": "Comment se passe le recrutement ?",
      "messageCount": 3
    }
  ]
}
```

| Code | Description |
|------|-------------|
| 200 | Succès |
| 404 | Entreprise introuvable |