#!/bin/bash
# One-shot Neo4j seeding, run by the `seed-neo4j` compose service.
# seed_neo4j.cypher starts with `MATCH (n) DETACH DELETE n`, so it must only
# ever run against an empty graph: existing data is never touched.

set -euo pipefail

CYPHER=(cypher-shell -a "${NEO4J_URI}" -u neo4j -p "${NEO4J_PASSWORD}" --format plain)

echo "[seed-neo4j] Waiting for Neo4j..."
until "${CYPHER[@]}" "RETURN 1" > /dev/null 2>&1; do
  sleep 2
done

count="$("${CYPHER[@]}" "MATCH (n) RETURN count(n)" | tail -n 1)"
if [ "${count}" != "0" ]; then
  echo "[seed-neo4j] Graph already has ${count} nodes, skipping."
  exit 0
fi

echo "[seed-neo4j] Seeding..."
"${CYPHER[@]}" < /seed/seed_neo4j.cypher > /dev/null
echo "[seed-neo4j] Done."
