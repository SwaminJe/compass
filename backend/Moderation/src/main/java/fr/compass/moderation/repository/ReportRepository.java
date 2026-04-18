package fr.compass.moderation.repository;

import fr.compass.moderation.entity.ReportEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ReportRepository implements PanacheRepositoryBase<ReportEntity, UUID> {
    public List<ReportEntity> findByReviewId(UUID reviewId) {
        return list("reviewId = ?1 ORDER BY createdAt DESC", reviewId);
    }

    public List<ReportEntity> findByMessageId(UUID messageId) {
        return list("messageId = ?1 ORDER BY createdAt DESC", messageId);
    }

    public long countByReviewId(UUID reviewId) {
        return count("reviewId = ?1", reviewId);
    }

    public long countByMessageId(UUID messageId) {
        return count("messageId = ?1", messageId);
    }
}
