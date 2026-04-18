package fr.compass.core.forum.repository;

import fr.compass.core.forum.entity.ForumThreadEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ForumThreadRepository implements PanacheRepositoryBase<ForumThreadEntity, UUID> {
    public List<ForumThreadEntity> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND status = ?2 ORDER BY updatedAt DESC", schoolId, ForumThreadEntity.ThreadStatus.visible);
    }

    public List<ForumThreadEntity> findByCompanyId(UUID companyId) {
        return list("company.id = ?1 AND status = ?2 ORDER BY updatedAt DESC", companyId, ForumThreadEntity.ThreadStatus.visible);
    }
}
