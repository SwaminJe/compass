package fr.compass.core.review.repository;

import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class IntershipReviewRepository implements PanacheRepositoryBase<InternshipReview, UUID> {

    @Inject
    EntityManager em;

    public List<InternshipReview> findByCompanyId(UUID companyId) {
        return list("company.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                companyId, ReviewEntity.ReviewStatus.published);
    }

    public List<InternshipReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                schoolId, ReviewEntity.ReviewStatus.published);
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findByCompanyIdPaged(UUID companyId, int page, int size) {
        String sql = """
                SELECT r.id, r.title, r.rating_global, r.user_id, r.anonymous, r.created_at, 'internship' as type
                FROM reviews r
                JOIN internship_reviews ir ON ir.review_id = r.id
                WHERE ir.company_id = :companyId AND r.status = 'published'
                ORDER BY r.created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        return em.createNativeQuery(sql)
                .setParameter("companyId", companyId)
                .setParameter("limit", size + 1)
                .setParameter("offset", page * size)
                .getResultList();
    }
}