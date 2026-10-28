-- ============================================================
-- Recalcule les moyennes et compteurs d'avis des écoles et entreprises
-- (à lancer après les seeds)
-- ============================================================
UPDATE schools s SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN school_reviews sr ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'),
    rating_courses_avg = COALESCE((SELECT AVG(sr.rating_courses) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_job_market_avg = COALESCE((SELECT AVG(sr.rating_job_market) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_teaching_avg = COALESCE((SELECT AVG(sr.rating_teaching) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_workload_avg = COALESCE((SELECT AVG(sr.rating_workload) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0),
    rating_faculty_avg = COALESCE((SELECT AVG(sr.rating_faculty) FROM school_reviews sr JOIN reviews r ON sr.review_id = r.id WHERE sr.school_id = s.id AND r.status = 'published'), 0);

UPDATE companies c SET
    rating_avg = COALESCE((SELECT AVG(r.rating_global) FROM reviews r JOIN internship_reviews ir ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    review_count = (SELECT COUNT(*) FROM reviews r JOIN internship_reviews ir ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'),
    rating_atmosphere_avg = COALESCE((SELECT AVG(ir.rating_atmosphere) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    rating_supervision_avg = COALESCE((SELECT AVG(ir.rating_supervision) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0),
    rating_tasks_avg = COALESCE((SELECT AVG(ir.rating_tasks) FROM internship_reviews ir JOIN reviews r ON ir.review_id = r.id WHERE ir.company_id = c.id AND r.status = 'published'), 0);
