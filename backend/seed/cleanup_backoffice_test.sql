-- ============================================================
-- NETTOYAGE DU SEED BACK-OFFICE
-- Supprime les avis et sujets forum de test (messages et signalements supprimes en cascade)
-- puis recalcule les moyennes d'EPITA
-- ============================================================

DELETE FROM reviews
WHERE id::text LIKE 'f1000000-%' OR id::text LIKE 'f2000000-%' OR id::text LIKE 'e1000000-%';

DELETE FROM forum_threads WHERE id::text LIKE 'e2000000-%';

UPDATE schools s SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'),
    rating_courses_avg = COALESCE((SELECT AVG(sr.rating_courses) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_job_market_avg = COALESCE((SELECT AVG(sr.rating_job_market) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_teaching_avg = COALESCE((SELECT AVG(sr.rating_teaching) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_workload_avg = COALESCE((SELECT AVG(sr.rating_workload) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_faculty_avg = COALESCE((SELECT AVG(sr.rating_faculty) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0)
WHERE s.id = 'a0000000-0000-0000-0000-000000000001';