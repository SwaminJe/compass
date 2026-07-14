package fr.compass.core.review.repository;

import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SchoolReviewRepository implements PanacheRepositoryBase<SchoolReview, UUID> {

    @Inject
    EntityManager em;

    public List<SchoolReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                schoolId, ReviewEntity.ReviewStatus.published);
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findAllBySchoolIdPaged(UUID schoolId, int page, int size) {
        String sql = """
                SELECT r.id, r.title, r.rating_global, r.user_id, r.anonymous, r.created_at, 'school' as type
                FROM reviews r
                JOIN school_reviews sr ON sr.review_id = r.id
                WHERE sr.school_id = :schoolId AND r.status = 'published'
                
                UNION ALL
                
                SELECT r.id, r.title, r.rating_global, r.user_id, r.anonymous, r.created_at, 'internship' as type
                FROM reviews r
                JOIN internship_reviews ir ON ir.review_id = r.id
                WHERE ir.school_id = :schoolId AND r.status = 'published'
                
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        return em.createNativeQuery(sql)
                .setParameter("schoolId", schoolId)
                .setParameter("limit", size + 1)
                .setParameter("offset", page * size)
                .getResultList();
    }

    public void updateSchoolReviewGlobalRating(UUID reviewId) {
        em.createNativeQuery("""
                UPDATE reviews r SET
                    rating_global = (
                        SELECT (
                            COALESCE(sr.rating_courses, 0) +
                            COALESCE(sr.rating_job_market, 0) +
                            COALESCE(sr.rating_teaching, 0) +
                            COALESCE(sr.rating_workload, 0) +
                            COALESCE(sr.rating_faculty, 0)
                        ) / 5.0
                        FROM school_reviews sr
                        WHERE sr.review_id = :reviewId
                    )
                WHERE r.id = :reviewId
                """)
                .setParameter("reviewId", reviewId)
                .executeUpdate();
    }

    public void recalculateSchoolStats(UUID schoolId) {
        em.createNativeQuery("""
                UPDATE schools s SET
                    rating_avg = COALESCE((
                        SELECT AVG(r.rating_global)
                        FROM reviews r
                        JOIN school_reviews sr ON sr.review_id = r.id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    review_count = (
                        SELECT COUNT(*)
                        FROM reviews r
                        JOIN school_reviews sr ON sr.review_id = r.id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ),
                    rating_courses_avg = COALESCE((
                        SELECT AVG(sr.rating_courses)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_job_market_avg = COALESCE((
                        SELECT AVG(sr.rating_job_market)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_teaching_avg = COALESCE((
                        SELECT AVG(sr.rating_teaching)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_workload_avg = COALESCE((
                        SELECT AVG(sr.rating_workload)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_faculty_avg = COALESCE((
                        SELECT AVG(sr.rating_faculty)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0)
                WHERE s.id = :schoolId
                """)
                .setParameter("schoolId", schoolId)
                .executeUpdate();
    }
}