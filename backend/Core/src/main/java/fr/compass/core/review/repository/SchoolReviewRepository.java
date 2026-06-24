package fr.compass.core.review.repository;

import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.inject.Inject;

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
}