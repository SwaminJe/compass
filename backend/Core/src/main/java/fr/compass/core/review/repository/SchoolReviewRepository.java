package fr.compass.core.review.repository;

import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SchoolReviewRepository implements PanacheRepositoryBase<SchoolReview, UUID> {
    public List<SchoolReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC", schoolId, ReviewEntity.ReviewStatus.published);
    }
}
