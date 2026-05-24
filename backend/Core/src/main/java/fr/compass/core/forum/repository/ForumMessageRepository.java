package fr.compass.core.forum.repository;

import fr.compass.core.forum.entity.ForumMessageEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ForumMessageRepository implements PanacheRepositoryBase<ForumMessageEntity, UUID> {
    public List<ForumMessageEntity> findByUserId(String uuid) {
        return list("userId = ?1 ORDER BY createdAt ASC", uuid);
    }

    public List<ForumMessageEntity> findByThreadId(UUID threadId) {
        return list("thread.id = ?1 AND status = ?2 ORDER BY createdAt ASC", threadId, ForumMessageEntity.MessageStatus.visible);
    }

    public Optional<ForumMessageEntity> findFirstByThreadId(UUID threadId) {
        return find("thread.id = ?1 AND isFirst = true", threadId).firstResultOptional();
    }

    public List<ForumMessageEntity> findPending() {
        return list("status = ?1 ORDER BY createdAt ASC", ForumMessageEntity.MessageStatus.pending);
    }
}
