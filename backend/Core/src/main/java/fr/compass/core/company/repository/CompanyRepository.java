package fr.compass.core.company.repository;

import fr.compass.core.company.entity.CompanyEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CompanyRepository implements PanacheRepositoryBase<CompanyEntity, UUID> {
    public List<CompanyEntity> findByNameContaining(String name) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + name + "%");
    }

    public List<CompanyEntity> findByCity(String city) {
        return list("LOWER(city) = LOWER(?1)", city);
    }

    public List<CompanyEntity> findAllValidated() {
        return list("validated = true ORDER BY ratingAvg DESC");
    }

    public List<CompanyEntity> findPending() {
        return list("validated = false");
    }
}
