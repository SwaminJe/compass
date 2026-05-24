package fr.compass.core.review.repository;

import java.util.List;
import java.util.UUID;

import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReviewRepository implements PanacheRepositoryBase<ReviewEntity, UUID> {
    public List<ReviewEntity> findByUserId(String userId) {
        return list("userId = ?1 ORDER BY createdAt DESC", userId);
    }

    public List<ReviewEntity> findPending() {
        return list("status = ?1 ORDER BY createdAt ASC", ReviewEntity.ReviewStatus.pending);
    }

    public List<ReviewEntity> findPublished() {
        return list("status = ?1 ORDER BY createdAt DESC",ReviewEntity.ReviewStatus.published);
    }

    public SchoolReview getSchoolReview(UUID reviewId) {
        return SchoolReview.find("review.id", reviewId).firstResult();
    }

    public InternshipReview getInternshipReview(UUID reviewId) {
        return InternshipReview.find("review.id", reviewId).firstResult();
    }
}
