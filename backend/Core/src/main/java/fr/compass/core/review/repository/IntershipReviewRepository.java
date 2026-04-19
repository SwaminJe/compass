package fr.compass.core.review.repository;

import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class IntershipReviewRepository implements PanacheRepositoryBase<InternshipReview, UUID> {
    public List<InternshipReview> findByCompanyId(UUID companyId) {
        return list("company.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC", companyId, ReviewEntity.ReviewStatus.published);
    }

    public List<InternshipReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC", schoolId, ReviewEntity.ReviewStatus.published);
    }
}
