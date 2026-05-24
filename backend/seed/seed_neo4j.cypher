// Suppression des données existantes
MATCH (n) DETACH DELETE n;

// Création des Écoles
CREATE (:School {name: 'EPITA', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {name: 'EPITECH', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {name: 'HEC Paris', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {name: 'Sciences Po Paris', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {name: 'CentraleSupelec', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {name: 'ESSEC Business School', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {name: 'Telecom Paris', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {name: 'INSA Lyon', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {name: 'EDHEC Business School', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {name: 'Mines ParisTech', ratingAvg: 4.75, reviewCount: 2});

// Création des Entreprises
CREATE (:Company {name: 'Capgemini', ratingAvg: 4.0, reviewCount: 10});
CREATE (:Company {name: 'BNP Paribas', ratingAvg: 3.9, reviewCount: 6});
CREATE (:Company {name: 'Airbus', ratingAvg: 4.5, reviewCount: 7});
CREATE (:Company {name: 'LOreal', ratingAvg: 4.1, reviewCount: 3});
CREATE (:Company {name: 'Societe Generale', ratingAvg: 4.0, reviewCount: 5});
CREATE (:Company {name: 'Thales', ratingAvg: 4.1, reviewCount: 8});
CREATE (:Company {name: 'Decathlon', ratingAvg: 0.0, reviewCount: 0});
CREATE (:Company {name: 'Renault', ratingAvg: 3.8, reviewCount: 5});
CREATE (:Company {name: 'Orange', ratingAvg: 3.7, reviewCount: 5});
CREATE (:Company {name: 'LVMH', ratingAvg: 4.5, reviewCount: 3});

// Création des Relations (via le nom)
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Capgemini'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Thales'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Orange'}) CREATE (s)-[:SENDS_INTERNS {weight: 1}]->(c);
MATCH (s:School {name: 'EPITECH'}), (c:Company {name: 'Capgemini'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);
MATCH (s:School {name: 'HEC Paris'}), (c:Company {name: 'BNP Paribas'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'HEC Paris'}), (c:Company {name: 'Societe Generale'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'CentraleSupelec'}), (c:Company {name: 'Airbus'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);