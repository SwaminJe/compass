-- ============================================================
-- Données de test pour les tests d'intégration
-- ============================================================

-- Schools
INSERT INTO schools (id, name, city, domains, key_points, description, rating_avg, review_count, rating_courses_avg, rating_job_market_avg, rating_teaching_avg, rating_workload_avg, rating_faculty_avg, created_at)
VALUES ('a0000000-0000-0000-0000-000000000001', 'EPITA', 'Paris',
        ARRAY['Informatique', 'IA'],
        ARRAY['Pédagogie par projets', 'Fort réseau'],
        'École d''ingénieurs spécialisée en informatique.',
        4.0, 1, 4.0, 4.5, 3.8, 2.7, 4.0, NOW());

-- Companies
INSERT INTO companies (id, name, city, sector, description, key_points, rating_avg, review_count, rating_atmosphere_avg, rating_supervision_avg, rating_tasks_avg, validated, created_at)
VALUES ('b0000000-0000-0000-0000-000000000001', 'Capgemini', 'Paris', 'Conseil & IT',
        'Groupe international de conseil et services numériques.',
        ARRAY['Leader mondial', 'Présence internationale'],
        4.0, 1, 4.2, 3.9, 3.9, TRUE, NOW());

-- Users schools
INSERT INTO user_schools (user_id, school_id, date_start, date_end)
VALUES ('tr10oRInMrWTIGIl4dtHG7yQZgp1', 'a0000000-0000-0000-0000-000000000001', '2021-09-01', '2024-06-30');

-- Users companies
INSERT INTO user_companies (user_id, company_id, date_start, date_end)
VALUES ('tr10oRInMrWTIGIl4dtHG7yQZgp1', 'b0000000-0000-0000-0000-000000000001', '2023-04-01', '2023-09-30');

-- Reviews
INSERT INTO reviews (id, user_id, title, type, date_start, date_end, rating_global, content, anonymous, status, created_at, updated_at)
VALUES ('d0000000-0000-0000-0000-000000000001', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'Une excellente formation en informatique', 'school',
        '2021-09-01', '2024-06-30', 4.5,
        'Très bonne école avec un excellent niveau en informatique et des projets très formateurs.',
        FALSE, 'published', NOW(), NOW()),
       ('d0000000-0000-0000-0000-000000000002', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'Formation solide mais exigeante', 'school',
        '2021-09-01', '2024-06-30', 3.5,
        'Bonne formation technique mais la charge de travail est très lourde en première année.',
        TRUE, 'published', NOW(), NOW()),
       ('d0000000-0000-0000-0000-000000000003', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'Une école qui prépare bien au monde professionnel', 'school',
        '2021-09-01', '2024-06-30', 4.0,
        'Très bonne école pour se former en informatique avec des cours pointus et des intervenants professionnels.',
        FALSE, 'pending', NOW(), NOW()),
       ('d0000000-0000-0000-0000-000000000004', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'Stage enrichissant en data engineering', 'internship',
        '2023-04-01', '2023-09-30', 4.0,
        'Stage de fin d''études chez Capgemini dans l''équipe data engineering avec des missions variées.',
        FALSE, 'published', NOW(), NOW());

-- School reviews
INSERT INTO school_reviews (id, review_id, school_id, program, rating_courses, rating_job_market, rating_teaching, rating_workload, rating_faculty)
VALUES ('e0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Ingénierie Informatique', 4.0, 4.5, 3.8, 2.7, 4.0),
       ('e0000000-0000-0000-0000-000000000002', 'd0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000001', 'Intelligence Artificielle', 4.0, 4.5, 3.8, 2.7, 4.0),
       ('e0000000-0000-0000-0000-000000000003', 'd0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'Cybersécurité', 4.0, 4.5, 3.8, 2.7, 4.0);

-- Internship reviews
INSERT INTO internship_reviews (id, review_id, company_id, position, type, duration_weeks, rating_atmosphere, rating_supervision, rating_tasks)
VALUES ('f0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000004', 'b0000000-0000-0000-0000-000000000001', 'Data Engineer', 'stage', 24, 4.2, 3.9, 3.9);

-- Forum threads
INSERT INTO forum_threads (id, user_id, school_id, company_id, title, status, created_at, updated_at)
VALUES ('a1000000-0000-0000-0000-000000000001', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'a0000000-0000-0000-0000-000000000001', NULL,
        'Comment se passe la sélection pour la majeure IA ?', 'visible', NOW(), NOW()),
       ('a1000000-0000-0000-0000-000000000002', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', NULL, 'b0000000-0000-0000-0000-000000000001',
        'Comment se passe le recrutement chez Capgemini ?', 'visible', NOW(), NOW());

-- Forum messages
INSERT INTO forum_messages (id, thread_id, user_id, content, is_first, report_count, status, anonymous, created_at)
VALUES ('a2000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'tr10oRInMrWTIGIl4dtHG7yQZgp1',
        'Bonjour, je cherche des informations sur la sélection pour la majeure IA à EPITA.',
        TRUE, 0, 'visible', FALSE, NOW()),
       ('a2000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000002', 'tr10oRInMrWTIGIl4dtHG7yQZgp1',
        'Bonjour, je voudrais savoir comment se déroule le processus de recrutement chez Capgemini.',
        TRUE, 0, 'visible', FALSE, NOW());
