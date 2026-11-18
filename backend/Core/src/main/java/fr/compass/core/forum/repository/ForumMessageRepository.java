package fr.compass.core.forum.repository;

import fr.compass.core.forum.entity.ForumMessageEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /** Visible message count of each thread, in a single query. Threads without messages are absent. */
    public Map<UUID, Long> countVisibleByThreadIds(Collection<UUID> threadIds) {
        Map<UUID, Long> counts = new HashMap<>();
        if (threadIds.isEmpty()) return counts;
        em.createQuery("""
                        SELECT m.thread.id, COUNT(m) FROM ForumMessageEntity m
                        WHERE m.thread.id IN :ids AND m.status = :status
                        GROUP BY m.thread.id
                        """, Object[].class)
                .setParameter("ids", threadIds)
                .setParameter("status", ForumMessageEntity.MessageStatus.visible)
                .getResultList()
                .forEach(row -> counts.put((UUID) row[0], (Long) row[1]));
        return counts;
    }

    /** Whether the opening message of each thread was posted anonymously, in a single query. */
    public Map<UUID, Boolean> firstMessageAnonymousByThreadIds(Collection<UUID> threadIds) {
        Map<UUID, Boolean> anonymous = new HashMap<>();
        if (threadIds.isEmpty()) return anonymous;
        em.createQuery("""
                        SELECT m.thread.id, m.anonymous FROM ForumMessageEntity m
                        WHERE m.thread.id IN :ids AND m.isFirst = true
                        """, Object[].class)
                .setParameter("ids", threadIds)
                .getResultList()
                .forEach(row -> anonymous.put((UUID) row[0], Boolean.TRUE.equals(row[1])));
        return anonymous;
    }

    public List<ForumMessageEntity> findByStatusPaged(ForumMessageEntity.MessageStatus status, int page, int size) {
        return find("status = ?1 order by createdAt asc", status)
                .page(page, size + 1)
                .list();
    }

    public Double getAverageAdminDecisionTimeSeconds() {
        Object result = em.createNativeQuery(
                        "SELECT AVG(EXTRACT(EPOCH FROM (admin_decision_at - pending_since))) FROM forum_messages WHERE admin_decision_at IS NOT NULL AND pending_since IS NOT NULL")
                .getSingleResult();
        return result != null ? ((Number) result).doubleValue() : 0.0;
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