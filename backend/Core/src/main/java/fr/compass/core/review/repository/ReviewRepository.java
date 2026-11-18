package fr.compass.core.review.repository;

import java.util.List;
import java.util.UUID;

import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class ReviewRepository implements PanacheRepositoryBase<ReviewEntity, UUID> {

    @Inject
    EntityManager em;

    public List<ReviewEntity> findByUserId(String userId) {
        return list("userId = ?1 ORDER BY createdAt DESC", userId);
    }

    public List<ReviewEntity> findPending() {
        return list("status = ?1 ORDER BY createdAt ASC", ReviewEntity.ReviewStatus.pending);
    }

    public List<ReviewEntity> findPublished() {
        return list("status = ?1 ORDER BY createdAt DESC",ReviewEntity.ReviewStatus.published);
    }

    public SchoolReview getSchoolReview(UUID reviewId) {
        return SchoolReview.find("review.id", reviewId).firstResult();
    }

    public InternshipReview getInternshipReview(UUID reviewId) {
        return InternshipReview.find("review.id", reviewId).firstResult();
    }

    public List<ReviewEntity> findByStatusPaged(ReviewEntity.ReviewStatus status, int page, int size) {
        return find("status = ?1 order by createdAt asc", status)
                .page(page, size + 1)
                .list();
    }

    public long countByAiDecision(ReviewEntity.AiDecision aiDecision) {
        return count("aiDecision = ?1", aiDecision);
    }

    public long countByAiDecisionAndStatus(ReviewEntity.AiDecision aiDecision, ReviewEntity.ReviewStatus status) {
        return count("aiDecision = ?1 AND status = ?2", aiDecision, status);
    }

    public Double getAverageAdminDecisionTimeSeconds() {
        Object result = em.createNativeQuery(
                        "SELECT AVG(EXTRACT(EPOCH FROM (admin_decision_at - pending_since))) FROM reviews WHERE admin_decision_at IS NOT NULL AND pending_since IS NOT NULL")
                .getSingleResult();
        return result != null ? ((Number) result).doubleValue() : 0.0;
    }

    public Double getAverageDecisionTimeSeconds() {
        Object result = em.createNativeQuery(
                        "SELECT AVG(EXTRACT(EPOCH FROM (ai_decision_at - created_at))) FROM reviews WHERE ai_decision_at IS NOT NULL")
                .getSingleResult();
        return result != null ? ((Number) result).doubleValue() : 0.0;
    }
}
