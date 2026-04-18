package fr.compass.core.like.repository;

import fr.compass.core.like.entity.LikeEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class LikeRepository implements PanacheRepositoryBase<LikeEntity, UUID> {
    public List<LikeEntity> findByUserId(String userId) {
        return list("userId = ?1 ORDER BY createdAt DESC", userId);
    }

    public Optional<LikeEntity> findByUserAndSchool(String userId, UUID schoolId) {
        return find("userId = ?1 AND school.id = ?2", userId, schoolId).firstResultOptional();
    }

    public Optional<LikeEntity> findByUserAndCompany(String userId, UUID companyId) {
        return find("userId = ?1 AND company.id = ?2", userId, companyId).firstResultOptional();
    }
}
