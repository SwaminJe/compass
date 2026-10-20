# Moderation

Modération automatique des avis et des messages du forum avec l'API Mistral. Active **uniquement en profil dev**.

← [Retour au README du backend](../README.md)

---

## En bref

| | |
|---|---|
| Port | 8083 (debug 5008) |
| Swagger | http://localhost:8083/swagger |
| Appelé par | Core, à la création d'un avis, d'un thread ou d'un message |
| Dépendance externe | API Mistral (`https://api.mistral.ai/v1/chat/completions`, modèle `mistral-medium-latest`), en dev uniquement |
| Lancement | `cd Moderation && mvn quarkus:dev -Ddebug=5008` |

---

## Fonctionnement

Le service construit un prompt (règles de modération et exemples, un prompt pour les avis et un pour le forum) avec le nom de l'école ou de l'entreprise et le texte reçu, l'envoie à Mistral et renvoie la classification :

| `category` | Signification |
|---|---|
| `ok` | Le contenu respecte les règles |
| `incertain` | Doute : revue humaine nécessaire |
| `rejete` | Violation claire d'une règle |

`reason` contient une courte explication, qui peut être montrée à l'auteur.

Ce que Core fait de la réponse (statuts, fallback) : voir [Core/README.md](../Core/README.md#modération).

---

## Endpoints

Schémas de requête et de réponse : voir Swagger (`/swagger`).

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/moderation/review` | **Aucune** | Modère un avis. Corps : `schoolOrCompany`, `review`. Réponse : `category`, `reason` |
| POST | `/moderation/forum` | **Aucune** | Modère un thread ou un message. Corps : `schoolOrCompany`, `message`. Réponse : `category`, `reason` |

| Code | Cas |
|---|---|
| 200 | Classification renvoyée |
| 400 | Champ vide ou manquant |
| 502 | Erreur de l'API Mistral ou réponse illisible |
| 503 | Modération désactivée (hors profil dev, ou pas de clé) |

---

## Mistral : dev uniquement

L'appel à Mistral n'est fait qu'en profil dev (`mvn quarkus:dev`). Configuration dans `src/main/resources/application.properties` :

```properties
mistral.enabled=false
%dev.mistral.enabled=true
%dev.mistral.api.key=${MISTRAL_API_KEY:}
```

| Situation | Comportement |
|---|---|
| Profil dev, `MISTRAL_API_KEY` définie | Appel à Mistral |
| Profil dev, `MISTRAL_API_KEY` absente | Le service démarre, chaque requête renvoie `503` |
| Autre profil (`prod`, `test`) | Pas d'appel à Mistral, chaque requête renvoie `503` |

Avec un `503`, Core enregistre le contenu en `pending` : il attend une décision d'un admin.

Pour activer Mistral en local, exporte la clé avant de lancer le service :

```bash
export MISTRAL_API_KEY=<ta clé>
cd Moderation
mvn quarkus:dev -Ddebug=5008
```

Chaque requête modérée consomme du quota Mistral.

---

## Configuration

| Propriété | Rôle |
|---|---|
| `quarkus.http.port` | Port HTTP (8083) |
| `mistral.enabled` | Active l'appel à Mistral (`true` seulement sous `%dev`) |
| `mistral.api.key` | Clé Mistral, définie seulement sous `%dev` à partir de `MISTRAL_API_KEY` |
| `firebase.service-account-path` | Chemin du fichier `firebase-service-account.json` (nécessaire au démarrage) |

---

## Tests

Ce service n'a pas de tests.
