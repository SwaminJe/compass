package fr.compass.core.user.repository;

import fr.compass.core.user.entity.UserSchoolEntity;
import fr.compass.core.user.entity.UserSchoolIdEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class UserSchoolRepository implements PanacheRepositoryBase<UserSchoolEntity, UserSchoolIdEntity> {
    public List<UserSchoolEntity> findByUserId(String userId)
    {
        return list("id.userId = ?1 ORDER BY dateStart DESC", userId);
    }
}
