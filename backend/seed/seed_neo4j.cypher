// Suppression des données existantes
MATCH (n) DETACH DELETE n;

// Création des Écoles
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000001', name: 'EPITA', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000002', name: 'EPITECH', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000003', name: 'HEC Paris', ratingAvg: 4.0, reviewCount: 3});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000004', name: 'Sciences Po Paris', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000005', name: 'CentraleSupelec', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000006', name: 'ESSEC Business School', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000007', name: 'Telecom Paris', ratingAvg: 4.25, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000008', name: 'INSA Lyon', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000009', name: 'EDHEC Business School', ratingAvg: 3.75, reviewCount: 2});
CREATE (:School {id: 'a0000000-0000-0000-0000-000000000010', name: 'Mines ParisTech', ratingAvg: 4.75, reviewCount: 2});

// Création des Entreprises
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000001', name: 'Capgemini', ratingAvg: 4.0, reviewCount: 10});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000002', name: 'BNP Paribas', ratingAvg: 3.9, reviewCount: 6});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000003', name: 'Airbus', ratingAvg: 4.5, reviewCount: 7});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000004', name: 'LOreal', ratingAvg: 4.1, reviewCount: 3});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000005', name: 'Societe Generale', ratingAvg: 4.0, reviewCount: 5});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000006', name: 'Thales', ratingAvg: 4.1, reviewCount: 8});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000007', name: 'Decathlon', ratingAvg: 0.0, reviewCount: 0});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000008', name: 'Renault', ratingAvg: 3.8, reviewCount: 5});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000009', name: 'Orange', ratingAvg: 3.7, reviewCount: 5});
CREATE (:Company {id: 'b0000000-0000-0000-0000-000000000010', name: 'LVMH', ratingAvg: 4.5, reviewCount: 3});

// Création des Relations
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Capgemini'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Thales'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'EPITA'}), (c:Company {name: 'Orange'}) CREATE (s)-[:SENDS_INTERNS {weight: 1}]->(c);
MATCH (s:School {name: 'EPITECH'}), (c:Company {name: 'Capgemini'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);
MATCH (s:School {name: 'HEC Paris'}), (c:Company {name: 'BNP Paribas'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'HEC Paris'}), (c:Company {name: 'Societe Generale'}) CREATE (s)-[:SENDS_INTERNS {weight: 2}]->(c);
MATCH (s:School {name: 'CentraleSupelec'}), (c:Company {name: 'Airbus'}) CREATE (s)-[:SENDS_INTERNS {weight: 3}]->(c);