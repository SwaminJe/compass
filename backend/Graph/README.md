# Graph

Graphe des écoles et des entreprises dans Neo4j, et recherche dans ce graphe.

← [Retour au README du backend](../README.md)

---

## En bref

| | |
|---|---|
| Port | 8081 (debug 5006) |
| Swagger | http://localhost:8081/swagger |
| Stockage | Neo4j (`bolt://localhost:7687`) |
| Lancement | `cd Graph && mvn quarkus:dev -Ddebug=5006` |

Neo4j se lance avec `docker compose up -d neo4j` depuis `backend/` (voir le [README du backend](../README.md#bases-de-données)).

---

## Modèle

| Élément | Propriétés |
|---|---|
| Nœud `School` | `id`, `name`, `ratingAvg`, `reviewCount` |
| Nœud `Company` | `id`, `name`, `ratingAvg`, `reviewCount` |
| Relation `(School)-[:SENDS_INTERNS]->(Company)` | `weight` |

- Les `id` sont ceux des écoles et entreprises de Core (UUID sous forme de texte).
- Core crée, modifie et supprime les nœuds quand un admin modifie une école ou une entreprise, et met à jour `ratingAvg` / `reviewCount` après recalcul des moyennes (`PATCH /{id}/stats`).
- `POST /sends-interns` crée la relation avec `weight = 1`, ou ajoute 1 à `weight` si elle existe déjà.

---

## Endpoints

Schémas de requête et de réponse : voir Swagger (`/swagger`). Niveaux d'auth : voir le [README du backend](../README.md#authentification).

### Écoles

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/schools` | Aucune | Liste des écoles |
| GET | `/schools/{id}` | Aucune | Une école |
| POST | `/schools` | Admin | Crée une école |
| PATCH | `/schools/{id}` | Admin | Modifie une école |
| PATCH | `/schools/{id}/stats` | Utilisateur inscrit | Met à jour `ratingAvg` et `reviewCount` |
| DELETE | `/schools/{id}` | Admin | Supprime une école |

### Entreprises

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/companies` | Aucune | Liste des entreprises |
| GET | `/companies/{id}` | Aucune | Une entreprise |
| POST | `/companies` | Admin | Crée une entreprise |
| PATCH | `/companies/{id}` | Admin | Modifie une entreprise |
| PATCH | `/companies/{id}/stats` | Utilisateur inscrit | Met à jour `ratingAvg` et `reviewCount` |
| DELETE | `/companies/{id}` | Admin | Supprime une entreprise |

### Relations école → entreprise

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| POST | `/sends-interns` | Utilisateur inscrit | Crée la relation `SENDS_INTERNS` (`schoolId`, `companyId`) ou incrémente son poids |
| GET | `/sends-interns/company/{companyId}` | Aucune | Relations d'une entreprise |
| GET | `/sends-interns/school/{schoolId}` | Aucune | Relations d'une école |

### Recherche

| Méthode | Chemin | Auth requise | Description |
|---|---|---|---|
| GET | `/search?name=...&type=...` | Aucune | Recherche par nom. `type` : `SCHOOL`, `COMPANY` ou `ALL` (par défaut) |

---

## Configuration

`src/main/resources/application.properties` :

| Propriété | Rôle |
|---|---|
| `quarkus.http.port` | Port HTTP (8081) |
| `quarkus.neo4j.uri` | URI Neo4j (`bolt://localhost:7687`) |
| `quarkus.neo4j.authentication.username` / `password` | Identifiants Neo4j |
| `firebase.service-account-path` | Chemin du fichier `firebase-service-account.json` |

---

## Tests

```bash
mvn test -pl Graph
```

À lancer depuis `backend/`.

- `service/*Test` : tests unitaires (Mockito).
- `resource/*Test` : `@QuarkusTest` sur les endpoints, avec le service correspondant mocké.
