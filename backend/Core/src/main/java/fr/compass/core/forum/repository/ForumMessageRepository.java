package fr.compass.core.forum.repository;

import fr.compass.core.forum.entity.ForumMessageEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ForumMessageRepository implements PanacheRepositoryBase<ForumMessageEntity, UUID> {
    @Inject
    EntityManager em;

    public List<ForumMessageEntity> findByUserId(String uuid) {
        return list("userId = ?1 ORDER BY createdAt ASC", uuid);
    }

    public List<ForumMessageEntity> findByThreadId(UUID threadId) {
        return list("thread.id = ?1 AND status = ?2 ORDER BY createdAt ASC", threadId, ForumMessageEntity.MessageStatus.visible);
    }

    public Optional<ForumMessageEntity> findFirstByThreadId(UUID threadId) {
        return find("thread.id = ?1 AND isFirst = true", threadId).firstResultOptional();
    }

    public List<ForumMessageEntity> findByStatusPaged(ForumMessageEntity.MessageStatus status, int page, int size) {
        return find("status = ?1 order by createdAt asc", status)
                .page(page, size + 1)
                .list();
    }

    public Double getAverageDecisionTimeSeconds() {
        Object result = em.createNativeQuery(
                        "SELECT AVG(EXTRACT(EPOCH FROM (ai_decision_at - created_at))) FROM forum_messages WHERE ai_decision_at IS NOT NULL")
                .getSingleResult();
        return result != null ? ((Number) result).doubleValue() : 0.0;
    }

    public long countByAiDecision(ForumMessageEntity.AiDecision aiDecision) {
        return count("aiDecision = ?1", aiDecision);
    }

    public long countByAiDecisionAndStatus(ForumMessageEntity.AiDecision aiDecision, ForumMessageEntity.MessageStatus status) {
        return count("aiDecision = ?1 AND status = ?2", aiDecision, status);
    }
}