package fr.compass.core.user.repository;

import fr.compass.core.user.entity.UserCompanyEntity;
import fr.compass.core.user.entity.UserCompanyIdEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class UserCompanyRepository implements PanacheRepositoryBase<UserCompanyEntity, UserCompanyIdEntity> {
    public List<UserCompanyEntity> findByUserId(String userId) {
        return list("id.userId = ?1 ORDER BY dateStart DESC", userId);
    }
}
