package fr.compass.core.review.repository;

import fr.compass.core.review.entity.ReportEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ReportRepository implements PanacheRepositoryBase<ReportEntity, UUID> {
    @Inject
    EntityManager em;

    public List<ReportEntity> findByReviewId(UUID reviewId) {
        return list("reviewId = ?1 ORDER BY createdAt DESC", reviewId);
    }

    public long countDistinctReporterByReviewId(UUID reviewId) {
        return em.createQuery(
                "SELECT COUNT(DISTINCT r.reporterId) FROM ReportEntity r WHERE r.reviewId = :reviewId",
                Long.class)
                .setParameter("reviewId", reviewId)
                .getSingleResult();
    }

    public List<ReportEntity> findByReviewIds(List<UUID> reviewIds) {
        if (reviewIds.isEmpty()) return List.of();
        return list("reviewId IN ?1 ORDER BY createdAt DESC", reviewIds);
    }

    public void deleteByReviewId(UUID reviewId) {
        delete("reviewId = ?1", reviewId);
    }

    public long countDistinctReporterByMessageId(UUID messageId) {
        return em.createQuery(
                        "SELECT COUNT(DISTINCT r.reporterId) FROM ReportEntity r WHERE r.messageId = :messageId",
                        Long.class)
                .setParameter("messageId", messageId)
                .getSingleResult();
    }

    public List<ReportEntity> findByMessageIds(List<UUID> messageIds) {
        if (messageIds.isEmpty()) return List.of();
        return list("messageId IN ?1 ORDER BY createdAt DESC", messageIds);
    }

    public void deleteByMessageId(UUID messageId) {
        delete("messageId = ?1", messageId);
    }
}
