-- ============================================================
-- SEED BACK-OFFICE (test local uniquement)
-- Couvre tous les cas de moderation : avis, sujets et reponses forum
-- en attente IA, signales par des utilisateurs, refuses par l'IA,
-- refuses par un admin, publies apres validation admin.
--
-- Relancable : supprime d'abord ses propres lignes, puis les recree.
--
-- Auteurs : uids fictifs (affiches "Anonymous", le bannissement repond 404).
-- Pour tester le bannissement, passer l'uid d'un compte Firebase jetable :
--   psql ... -v ban_uid=<uid>
-- ============================================================

\set ON_ERROR_STOP on

\if :{?ban_uid}
\else
\set ban_uid 'seed_bo_ban'
\endif

\set alice 'seed_bo_alice'
\set bob 'seed_bo_bob'
\set chloe 'seed_bo_chloe'

\set epita 'a0000000-0000-0000-0000-000000000001'
\set epitech 'a0000000-0000-0000-0000-000000000002'
\set hec 'a0000000-0000-0000-0000-000000000003'
\set capgemini 'b0000000-0000-0000-0000-000000000001'
\set bnp 'b0000000-0000-0000-0000-000000000002'
\set airbus 'b0000000-0000-0000-0000-000000000003'
\set loreal 'b0000000-0000-0000-0000-000000000004'

BEGIN;

DELETE FROM reviews
WHERE id::text LIKE 'f1000000-%' OR id::text LIKE 'f2000000-%' OR id::text LIKE 'e1000000-%';
DELETE FROM forum_threads WHERE id::text LIKE 'e2000000-%';

-- ============================================================
-- AVIS EN SERIE (pagination) : 12 avis en attente IA + 3 avis signales
-- ============================================================

INSERT INTO reviews (id, user_id, type, date_start, date_end, rating_global, title, content, anonymous, status, rejection_reason,
                     ai_decision, ai_decision_at, pending_since, created_at)
SELECT
    ('f1000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid,
    (ARRAY[:'alice', :'bob', :'chloe', :'ban_uid'])[1 + n % 4],
    'school', '2022-09-01', '2025-06-30', 3,
    'Avis test IA ' || n,
    CASE
        WHEN n = 1 THEN 'Avis long pour tester le bouton Lire tout. ' || repeat('Ce texte est volontairement long pour depasser la limite d''apercu du back-office. ', 5)
        ELSE 'Contenu de test numero ' || n || ' pour verifier la moderation IA dans le back-office.'
    END,
    n % 3 = 0,
    'pending',
    'Contenu a verifier',
    'incertain',
    NOW() - (n || ' hours')::interval + interval '4 seconds',
    NOW() - (n || ' hours')::interval + interval '4 seconds',
    NOW() - (n || ' hours')::interval
FROM generate_series(1, 12) AS n;

INSERT INTO school_reviews (review_id, school_id, program, rating_courses)
SELECT ('f1000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid, :'epita'::uuid, 'Test back-office', 3
FROM generate_series(1, 12) AS n;

INSERT INTO reviews (id, user_id, type, date_start, date_end, rating_global, title, content, anonymous, status, rejection_reason,
                     ai_decision, ai_decision_at, pending_since, created_at)
SELECT
    ('f2000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid,
    (ARRAY[:'alice', :'bob', :'ban_uid'])[n],
    'school', '2022-09-01', '2025-06-30', 2,
    'Avis test signale ' || n,
    'Contenu de test numero ' || n || ' signale par des utilisateurs.',
    FALSE,
    'pending',
    'Signalement de test',
    'ok',
    NOW() - interval '10 days',
    NOW() - (n || ' hours')::interval,
    NOW() - interval '10 days'
FROM generate_series(1, 3) AS n;

INSERT INTO school_reviews (review_id, school_id, program, rating_courses)
SELECT ('f2000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid, :'epita'::uuid, 'Test back-office', 2
FROM generate_series(1, 3) AS n;

INSERT INTO reports (reporter_id, review_id, reason)
SELECT
    'seed_bo_reporter_' || r,
    ('f2000000-0000-0000-0000-' || lpad(n::text, 12, '0'))::uuid,
    'Signalement de test'
FROM generate_series(1, 3) AS n, generate_series(1, 3) AS r
WHERE r <= n + 2;

-- ============================================================
-- AVIS : UN CAS PAR SITUATION
-- ============================================================

INSERT INTO reviews (id, user_id, type, date_start, date_end, rating_global, title, content, anonymous, status, rejection_reason,
                     ai_decision, ai_confidence, ai_decision_at, pending_since, admin_decision_at, created_at) VALUES
-- En attente, IA incertaine -> Signalements IA / Avis a verifier
('e1000000-0000-0000-0000-000000000001', :'alice', 'school', '2021-09-01', '2024-06-30', 3,
 'Profs top, administration a revoir',
 'Les cours de deuxieme annee sont tres bien, mais l''administration perd regulierement nos dossiers et ne repond jamais aux mails.',
 FALSE, 'pending', 'Critique de l''administration, ton limite.', 'incertain', 55,
 NOW() - interval '3 hours', NOW() - interval '3 hours', NULL, NOW() - interval '3 hours'),
('e1000000-0000-0000-0000-000000000002', :'bob', 'school', '2020-09-01', '2023-06-30', 2,
 'Le directeur des etudes est incompetent',
 'Le directeur des etudes de la filiere est incompetent et meprisant avec les etudiants, tout le monde le sait.',
 TRUE, 'pending', 'Attaque visant une personne identifiable par sa fonction.', 'incertain', 48,
 NOW() - interval '26 hours', NOW() - interval '26 hours', NULL, NOW() - interval '26 hours'),
('e1000000-0000-0000-0000-000000000003', :'chloe', 'internship', '2024-02-01', '2024-07-31', 4,
 'Bon stage mais horaires lourds',
 'Equipe sympa et missions interessantes, par contre on finissait souvent apres 20h sans que ce soit compte.',
 FALSE, 'pending', 'Possible mise en cause de l''employeur sur le temps de travail.', 'incertain', 61,
 NOW() - interval '50 minutes', NOW() - interval '50 minutes', NULL, NOW() - interval '50 minutes'),
-- En attente, IA indisponible (pas de decision)
('e1000000-0000-0000-0000-000000000004', :'ban_uid', 'internship', '2023-09-01', '2024-08-31', 1,
 'Alternance a fuir',
 'Une alternance ou on ne m''a rien appris, mon tuteur etait absent la moitie du temps et je faisais des photocopies.',
 FALSE, 'pending', NULL, NULL, NULL,
 NULL, NOW() - interval '2 days', NULL, NOW() - interval '2 days'),
-- Publie puis signale -> Signalements utilisateurs / Avis signales
('e1000000-0000-0000-0000-000000000005', :'alice', 'school', '2019-09-01', '2022-06-30', 5,
 'Meilleure ecole de France',
 'Franchement la meilleure ecole, les autres ecoles d''informatique sont des arnaques, n''y allez pas.',
 FALSE, 'pending', 'Denigrement des autres ecoles', 'ok', 90,
 NOW() - interval '30 days', NOW() - interval '5 hours', NULL, NOW() - interval '30 days'),
('e1000000-0000-0000-0000-000000000006', :'ban_uid', 'internship', '2024-01-08', '2024-06-28', 2,
 'Manager toxique',
 'Mon manager Jean D. criait sur les stagiaires tous les jours, je deconseille fortement cette equipe.',
 FALSE, 'pending', 'Nom d''une personne', 'ok', 72,
 NOW() - interval '20 days', NOW() - interval '1 day', NULL, NOW() - interval '20 days'),
('e1000000-0000-0000-0000-000000000007', :'bob', 'school', '2022-09-01', '2025-06-30', 3,
 'Avis anonyme signale',
 'Bonne ambiance generale, mais certains etudiants trichent aux partiels et personne ne dit rien.',
 TRUE, 'pending', 'Accusation sans preuve', 'ok', 80,
 NOW() - interval '12 days', NOW() - interval '30 minutes', NULL, NOW() - interval '12 days'),
-- Refuses par l'IA -> Avis refuses / Par l'IA
('e1000000-0000-0000-0000-000000000008', :'bob', 'school', '2021-09-01', '2024-06-30', 1,
 'Nul nul nul',
 'Ecole de nuls, profs de nuls, allez tous vous faire voir, je ne recommande a personne.',
 FALSE, 'rejected', 'Propos insultants et vulgaires.', 'rejete', 97,
 NOW() - interval '4 days', NULL, NULL, NOW() - interval '4 days'),
('e1000000-0000-0000-0000-000000000009', :'ban_uid', 'internship', '2024-03-01', '2024-08-31', 1,
 'Contactez-moi pour des stages',
 'Je vends des conventions de stage remplies, contactez-moi en message prive pour un tarif avantageux.',
 FALSE, 'rejected', 'Spam ou contenu commercial.', 'rejete', 99,
 NOW() - interval '6 days', NULL, NULL, NOW() - interval '6 days'),
('e1000000-0000-0000-0000-000000000010', :'chloe', 'school', '2022-09-01', '2025-06-30', 2,
 'Hors sujet total',
 'Je viens de demenager et mon nouvel appartement est super, la cuisine est enorme et le quartier est calme.',
 TRUE, 'rejected', 'Contenu sans rapport avec l''etablissement.', 'rejete', 93,
 NOW() - interval '9 days', NULL, NULL, NOW() - interval '9 days'),
-- Refuses par un admin -> Avis refuses / Par un admin
('e1000000-0000-0000-0000-000000000011', :'alice', 'school', '2020-09-01', '2023-06-30', 2,
 'Administration lamentable',
 'L''administration est lamentable, la secretaire Mme Martin est la pire personne que j''ai rencontree.',
 FALSE, 'rejected', 'Mise en cause nominative d''une employee.', 'incertain', 52,
 NOW() - interval '3 days', NOW() - interval '3 days', NOW() - interval '2 days', NOW() - interval '3 days'),
('e1000000-0000-0000-0000-000000000012', :'chloe', 'internship', '2023-06-01', '2023-08-31', 3,
 'Stage correct apres signalements',
 'Stage correct dans l''ensemble mais le salaire annonce n''a jamais ete verse en entier, c''est du vol.',
 FALSE, 'rejected', 'Accusation non verifiable.', 'ok', 85,
 NOW() - interval '40 days', NOW() - interval '8 days', NOW() - interval '7 days', NOW() - interval '40 days'),
-- Publies (statistiques) : valide par l'IA, valide par un admin
('e1000000-0000-0000-0000-000000000013', :'bob', 'school', '2021-09-01', '2024-06-30', 4,
 'Formation solide',
 'Formation solide avec beaucoup de projets en groupe, on sort avec un vrai portfolio. Je recommande.',
 FALSE, 'published', NULL, 'ok', 95,
 NOW() - interval '15 days', NULL, NULL, NOW() - interval '15 days'),
('e1000000-0000-0000-0000-000000000014', :'alice', 'school', '2020-09-01', '2023-06-30', 4,
 'Bonne ecole malgre le prix',
 'Les frais de scolarite sont tres eleves mais l''accompagnement vers l''emploi est vraiment efficace.',
 FALSE, 'published', NULL, 'incertain', 58,
 NOW() - interval '6 days', NOW() - interval '6 days', NOW() - interval '5 days' + interval '4 hours', NOW() - interval '6 days');

INSERT INTO school_reviews (review_id, school_id, program, rating_courses, rating_job_market, rating_teaching, rating_workload, rating_faculty) VALUES
('e1000000-0000-0000-0000-000000000001', :'epita', 'Cycle ingenieur', 4, 3, 4, 3, 2),
('e1000000-0000-0000-0000-000000000002', :'epitech', 'Programme Grande Ecole', 2, 3, 2, 3, 1),
('e1000000-0000-0000-0000-000000000005', :'epita', 'Cycle ingenieur', 5, 5, 5, 4, 5),
('e1000000-0000-0000-0000-000000000007', :'hec', 'Grande Ecole', 3, 4, 3, 3, 3),
('e1000000-0000-0000-0000-000000000008', :'epitech', 'Programme Grande Ecole', 1, 1, 1, 1, 1),
('e1000000-0000-0000-0000-000000000010', :'epita', 'Bachelor', 2, 2, 2, 2, 2),
('e1000000-0000-0000-0000-000000000011', :'epita', 'Cycle ingenieur', 2, 3, 2, 2, 1),
('e1000000-0000-0000-0000-000000000013', :'epita', 'Cycle ingenieur', 4, 4, 4, 3, 4),
('e1000000-0000-0000-0000-000000000014', :'epita', 'Cycle ingenieur', 4, 5, 4, 3, 4);

INSERT INTO internship_reviews (review_id, company_id, school_id, position, type, duration_weeks, search_duration_weeks,
                                rating_atmosphere, rating_supervision, rating_tasks, salary_range) VALUES
('e1000000-0000-0000-0000-000000000003', :'capgemini', :'epita', 'Developpeur Java', 'stage', 26, 6, 4, 3, 4, 'between_1200_and_1500'),
('e1000000-0000-0000-0000-000000000004', :'airbus', :'epita', 'Assistant ingenieur', 'alternance', 52, 10, 1, 1, 1, 'between_800_and_1200'),
('e1000000-0000-0000-0000-000000000006', :'bnp', :'epitech', 'Data analyst', 'stage', 24, 4, 1, 2, 3, 'between_1200_and_1500'),
('e1000000-0000-0000-0000-000000000009', :'loreal', NULL, 'Stagiaire marketing', 'stage', 26, 2, 1, 1, 1, 'none'),
('e1000000-0000-0000-0000-000000000012', :'capgemini', :'hec', 'Consultant junior', 'stage', 12, 8, 3, 3, 3, 'between_500_and_800');

INSERT INTO reports (reporter_id, review_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e1000000-0000-0000-0000-000000000005'::uuid,
       (ARRAY['Denigrement des autres ecoles', 'Propos excessifs', 'Avis partial'])[r]
FROM generate_series(1, 3) AS r;

INSERT INTO reports (reporter_id, review_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e1000000-0000-0000-0000-000000000006'::uuid,
       (ARRAY['Nom d''une personne', 'Harcelement', 'Nom d''une personne', 'Diffamation'])[r]
FROM generate_series(1, 4) AS r;

INSERT INTO reports (reporter_id, review_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e1000000-0000-0000-0000-000000000007'::uuid,
       (ARRAY['Accusation sans preuve', 'Accusation sans preuve', 'Faux avis'])[r]
FROM generate_series(1, 3) AS r;

INSERT INTO reports (reporter_id, review_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e1000000-0000-0000-0000-000000000012'::uuid, 'Accusation de vol'
FROM generate_series(1, 3) AS r;

-- ============================================================
-- FORUM : SUJETS (premier message) ET REPONSES
-- ============================================================

INSERT INTO forum_threads (id, user_id, school_id, company_id, title, status, created_at, updated_at) VALUES
('e2000000-0000-0000-0000-000000000001', :'alice', :'epita', NULL, 'Quelle majeure choisir en cycle ingenieur ?', 'visible', NOW() - interval '10 days', NOW() - interval '1 hour'),
('e2000000-0000-0000-0000-000000000002', :'chloe', :'epitech', NULL, 'Les piscines valent-elles le coup ?', 'pending', NOW() - interval '2 hours', NOW() - interval '2 hours'),
('e2000000-0000-0000-0000-000000000003', :'ban_uid', NULL, :'capgemini', 'Arnaque sur les salaires des stagiaires', 'pending', NOW() - interval '8 days', NOW() - interval '6 hours'),
('e2000000-0000-0000-0000-000000000004', :'bob', :'hec', NULL, 'Gagnez de l''argent facilement', 'rejected', NOW() - interval '3 days', NOW() - interval '3 days'),
('e2000000-0000-0000-0000-000000000005', :'alice', NULL, :'airbus', 'Processus de recrutement en alternance', 'visible', NOW() - interval '20 days', NOW() - interval '4 hours'),
('e2000000-0000-0000-0000-000000000006', :'bob', NULL, :'bnp', 'Ambiance dans les equipes IT ?', 'pending', NOW() - interval '1 day', NOW() - interval '1 day'),
('e2000000-0000-0000-0000-000000000007', :'chloe', :'epita', NULL, 'Logement pres du campus', 'visible', NOW() - interval '5 days', NOW() - interval '5 days'),
('e2000000-0000-0000-0000-000000000008', :'ban_uid', :'epita', NULL, 'Le prof de maths est un incapable', 'rejected', NOW() - interval '4 days', NOW() - interval '3 days');

INSERT INTO forum_messages (id, thread_id, user_id, content, is_first, report_count, status, rejection_reason,
                            ai_decision, ai_confidence, ai_decision_at, pending_since, admin_decision_at, anonymous, created_at) VALUES
-- Sujet 1 visible et ses reponses
('e3000000-0000-0000-0000-000000000101', 'e2000000-0000-0000-0000-000000000001', :'alice',
 'Je suis en premiere annee de cycle et j''hesite entre SRS et SCIA, des retours ?',
 TRUE, 0, 'visible', NULL, 'ok', 96, NOW() - interval '10 days', NULL, NULL, FALSE, NOW() - interval '10 days'),
('e3000000-0000-0000-0000-000000000102', 'e2000000-0000-0000-0000-000000000001', :'bob',
 'SCIA c''est bien mais certains profs sont vraiment nuls, faut le savoir avant de choisir.',
 FALSE, 0, 'pending', 'Critique generale de l''equipe pedagogique, ton limite.', 'incertain', 57, NOW() - interval '7 hours', NOW() - interval '7 hours', NULL, FALSE, NOW() - interval '7 hours'),
('e3000000-0000-0000-0000-000000000103', 'e2000000-0000-0000-0000-000000000001', :'ban_uid',
 'Prends SRS, et si tu veux je te revends mes anciens projets corriges, ecris-moi.',
 FALSE, 3, 'pending', 'Vente de projets', 'ok', 70, NOW() - interval '9 days', NOW() - interval '1 hour', NULL, FALSE, NOW() - interval '9 days'),
('e3000000-0000-0000-0000-000000000104', 'e2000000-0000-0000-0000-000000000001', :'chloe',
 'Va te faire voir avec ta question debile.',
 FALSE, 0, 'rejected', 'Propos insultants.', 'rejete', 98, NOW() - interval '8 days', NULL, NULL, FALSE, NOW() - interval '8 days'),
('e3000000-0000-0000-0000-000000000105', 'e2000000-0000-0000-0000-000000000001', :'alice',
 'J''ai fait SRS, c''est tres oriente securite et les debouches sont excellents.',
 FALSE, 0, 'visible', NULL, 'ok', 97, NOW() - interval '8 days', NULL, NULL, FALSE, NOW() - interval '8 days'),
('e3000000-0000-0000-0000-000000000106', 'e2000000-0000-0000-0000-000000000001', :'bob',
 'Les deux se valent, regarde surtout les stages proposes en fin de cursus.',
 FALSE, 0, 'pending', NULL, NULL, NULL, NULL, NOW() - interval '20 minutes', NULL, TRUE, NOW() - interval '20 minutes'),
('e3000000-0000-0000-0000-000000000107', 'e2000000-0000-0000-0000-000000000001', :'chloe',
 'SCIA c''est pour les fils a papa, les profs notent a la tete du client.',
 FALSE, 3, 'rejected', 'Propos discriminants.', 'ok', 71, NOW() - interval '6 days', NOW() - interval '3 days', NOW() - interval '2 days', FALSE, NOW() - interval '6 days'),
-- Sujet 2 en attente IA
('e3000000-0000-0000-0000-000000000201', 'e2000000-0000-0000-0000-000000000002', :'chloe',
 'On m''a dit que les piscines etaient un enfer et que la moitie abandonne, c''est vrai ou exagere ?',
 TRUE, 0, 'pending', 'Question sensible sur le taux d''abandon.', 'incertain', 63, NOW() - interval '2 hours', NOW() - interval '2 hours', NULL, FALSE, NOW() - interval '2 hours'),
-- Sujet 3 publie puis signale
('e3000000-0000-0000-0000-000000000301', 'e2000000-0000-0000-0000-000000000003', :'ban_uid',
 'Capgemini paie ses stagiaires en retard tous les mois, c''est une arnaque organisee, boycottez-les.',
 TRUE, 4, 'pending', 'Diffamation', 'ok', 66, NOW() - interval '8 days', NOW() - interval '6 hours', NULL, FALSE, NOW() - interval '8 days'),
-- Sujet 4 refuse par l'IA
('e3000000-0000-0000-0000-000000000401', 'e2000000-0000-0000-0000-000000000004', :'bob',
 'Gagnez 500 euros par jour depuis chez vous, cliquez sur le lien dans ma bio !!!',
 TRUE, 0, 'rejected', 'Spam.', 'rejete', 99, NOW() - interval '3 days', NULL, NULL, FALSE, NOW() - interval '3 days'),
-- Sujet 5 visible, reponses en attente et signalee
('e3000000-0000-0000-0000-000000000501', 'e2000000-0000-0000-0000-000000000005', :'alice',
 'Combien d''entretiens avez-vous passe pour une alternance chez Airbus ?',
 TRUE, 0, 'visible', NULL, 'ok', 98, NOW() - interval '20 days', NULL, NULL, FALSE, NOW() - interval '20 days'),
('e3000000-0000-0000-0000-000000000502', 'e2000000-0000-0000-0000-000000000005', :'chloe',
 'Trois entretiens, dont un technique assez dur. La RH Sophie L. etait tres desagreable.',
 FALSE, 3, 'pending', 'Nom d''une personne', 'ok', 75, NOW() - interval '15 days', NOW() - interval '4 hours', NULL, TRUE, NOW() - interval '15 days'),
('e3000000-0000-0000-0000-000000000503', 'e2000000-0000-0000-0000-000000000005', :'bob',
 'Deux entretiens pour moi, le process a dure un mois environ.',
 FALSE, 0, 'visible', NULL, 'incertain', 60, NOW() - interval '12 days', NOW() - interval '12 days', NOW() - interval '11 days', FALSE, NOW() - interval '12 days'),
-- Sujet 6 en attente IA, anonyme
('e3000000-0000-0000-0000-000000000601', 'e2000000-0000-0000-0000-000000000006', :'bob',
 'Est-ce que les equipes IT font vraiment du teletravail ou c''est du flan dans les annonces ?',
 TRUE, 0, 'pending', 'Possible critique de l''employeur.', 'incertain', 59, NOW() - interval '1 day', NOW() - interval '1 day', NULL, TRUE, NOW() - interval '1 day'),
-- Sujet 7 valide par un admin
('e3000000-0000-0000-0000-000000000701', 'e2000000-0000-0000-0000-000000000007', :'chloe',
 'Vous conseillez quel quartier pour se loger pres du campus du Kremlin-Bicetre ?',
 TRUE, 0, 'visible', NULL, 'incertain', 62, NOW() - interval '5 days', NOW() - interval '5 days', NOW() - interval '5 days' + interval '2 hours', FALSE, NOW() - interval '5 days'),
-- Sujet 8 refuse par un admin
('e3000000-0000-0000-0000-000000000801', 'e2000000-0000-0000-0000-000000000008', :'ban_uid',
 'Le prof de maths de deuxieme annee est un incapable, il faudrait le virer.',
 TRUE, 0, 'rejected', 'Attaque visant un enseignant.', 'incertain', 51, NOW() - interval '4 days', NOW() - interval '4 days', NOW() - interval '3 days', FALSE, NOW() - interval '4 days');

INSERT INTO reports (reporter_id, message_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e3000000-0000-0000-0000-000000000107'::uuid,
       (ARRAY['Propos discriminants', 'Insulte', 'Accusation sans preuve'])[r]
FROM generate_series(1, 3) AS r;

INSERT INTO reports (reporter_id, message_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e3000000-0000-0000-0000-000000000103'::uuid,
       (ARRAY['Vente de projets', 'Triche', 'Spam'])[r]
FROM generate_series(1, 3) AS r;

INSERT INTO reports (reporter_id, message_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e3000000-0000-0000-0000-000000000301'::uuid,
       (ARRAY['Diffamation', 'Diffamation', 'Propos excessifs', 'Faux'])[r]
FROM generate_series(1, 4) AS r;

INSERT INTO reports (reporter_id, message_id, reason)
SELECT 'seed_bo_reporter_' || r, 'e3000000-0000-0000-0000-000000000502'::uuid,
       (ARRAY['Nom d''une personne', 'Harcelement', 'Nom d''une personne'])[r]
FROM generate_series(1, 3) AS r;

-- ============================================================
-- MOYENNES DES ECOLES TOUCHEES PAR LES AVIS PUBLIES
-- ============================================================

UPDATE schools s SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'),
    rating_courses_avg = COALESCE((SELECT AVG(sr.rating_courses) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_job_market_avg = COALESCE((SELECT AVG(sr.rating_job_market) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_teaching_avg = COALESCE((SELECT AVG(sr.rating_teaching) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_workload_avg = COALESCE((SELECT AVG(sr.rating_workload) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_faculty_avg = COALESCE((SELECT AVG(sr.rating_faculty) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0)
WHERE s.id = :'epita';

COMMIT;
