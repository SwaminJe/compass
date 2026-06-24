package fr.compass.core.review.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.review.dto.PagedReviewResponse;
import fr.compass.core.review.dto.ReviewCardResponse;
import fr.compass.core.review.dto.ReviewDetailResponse;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.IntershipReviewRepository;
import fr.compass.core.review.repository.ReviewRepository;
import fr.compass.core.review.repository.SchoolReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class ReviewService {

    @Inject
    ReviewRepository reviewRepository;

    @Inject
    SchoolReviewRepository schoolReviewRepository;

    @Inject
    IntershipReviewRepository internshipReviewRepository;

    public PagedReviewResponse getBySchool(UUID schoolId, int page, int size) {
        List<Object[]> rows = schoolReviewRepository.findAllBySchoolIdPaged(schoolId, page, size);
        return toPagedResponse(rows, size);
    }

    public PagedReviewResponse getByCompany(UUID companyId, int page, int size) {
        List<Object[]> rows = internshipReviewRepository.findByCompanyIdPaged(companyId, page, size);
        return toPagedResponse(rows, size);
    }

    public ReviewDetailResponse getById(UUID id) {
        ReviewEntity review = reviewRepository.findById(id);
        if (review == null) throw new WebApplicationException("Review not found", 404);

        String displayName = resolveDisplayName(review);

        if (review.getType() == ReviewEntity.ReviewType.school) {
            SchoolReview sr = reviewRepository.getSchoolReview(id);
            if (sr == null) throw new WebApplicationException("School review not found", 404);
            return new ReviewDetailResponse(
                    review.getId(), review.getTitle(), Objects.equals(displayName, "Anonyme") ? null : review.getUserId(), displayName, "school",
                    review.getDateStart(), review.getDateEnd(), review.getRatingGlobal(),
                    review.getContent(), review.getCreatedAt(),
                    sr.getSchool().getId(), sr.getSchool().getName(), sr.getProgram(),
                    sr.getRatingCourses(), sr.getRatingJobMmarket(), sr.getRatingTeaching(),
                    sr.getRatingWorkload(), sr.getRatingFaculty(),
                    null, null, null, null, null, null, null, null, null, null
            );
        }

        InternshipReview ir = reviewRepository.getInternshipReview(id);
        if (ir == null) throw new WebApplicationException("Internship review not found", 404);
        return new ReviewDetailResponse(
                review.getId(), review.getTitle(), Objects.equals(displayName, "Anonyme") ? null : review.getUserId(), displayName, "internship",
                review.getDateStart(), review.getDateEnd(), review.getRatingGlobal(),
                review.getContent(), review.getCreatedAt(),
                ir.getSchool() != null ? ir.getSchool().getId() : null,
                ir.getSchool() != null ? ir.getSchool().getName() : null,
                null, null, null, null, null, null,
                ir.getCompany().getId(), ir.getCompany().getName(),
                ir.getPosition(), ir.getType().name(), ir.getDurationWeeks(),
                ir.getSearchDurationWeeks(), ir.getRatingAtmosphere(),
                ir.getRatingSupervision(), ir.getRatingTasks(),
                ir.getSalaryRange() != null ? ir.getSalaryRange().name() : null
        );
    }

    private PagedReviewResponse toPagedResponse(List<Object[]> rows, int size) {
        boolean hasNext = rows.size() > size;
        List<Object[]> slice = hasNext ? rows.subList(0, size) : rows;

        List<ReviewCardResponse> items = new ArrayList<>();
        for (Object[] row : slice) {
            UUID id = (UUID) row[0];
            String title = (String) row[1];
            Float ratingGlobal = ((Number) row[2]).floatValue();
            String userId = (String) row[3];
            Boolean anonymous = (Boolean) row[4];
            String type = (String) row[6];

            String displayName = resolveDisplayNameFromFields(anonymous, userId);
            items.add(new ReviewCardResponse(id, title, ratingGlobal, displayName, type));
        }

        return new PagedReviewResponse(items, hasNext);
    }

    private String resolveDisplayName(ReviewEntity review) {
        return resolveDisplayNameFromFields(review.getAnonymous(), review.getUserId());
    }

    private String resolveDisplayNameFromFields(Boolean anonymous, String userId) {
        if (Boolean.TRUE.equals(anonymous) || userId == null) return "Anonyme";
        try {
            String name = FirebaseAuth.getInstance().getUser(userId).getDisplayName();
            return (name != null && !name.isBlank()) ? name : "Anonyme";
        } catch (Exception e) {
            return "Anonyme";
        }
    }
}