package fr.compass.core.review.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.company.repository.CompanyRepository;
import fr.compass.core.review.client.ModerationClient;
import fr.compass.core.review.dto.*;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReportEntity;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.IntershipReviewRepository;
import fr.compass.core.review.repository.ReportRepository;
import fr.compass.core.review.repository.ReviewRepository;
import fr.compass.core.review.repository.SchoolReviewRepository;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.school.repository.SchoolRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class ReviewService {

    private static final String MODERATION_UNAVAILABLE_REASON = "Modération automatique indisponible, revue manuelle nécessaire.";

    @Inject
    ReviewRepository reviewRepository;

    @Inject
    SchoolReviewRepository schoolReviewRepository;

    @Inject
    IntershipReviewRepository internshipReviewRepository;

    @Inject
    SchoolRepository schoolRepository;

    @Inject
    CompanyRepository companyRepository;

    @Inject
    ModerationClient moderationClient;

    @Inject
    ReportRepository reportRepository;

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

    @Transactional
    public CreateReviewReponse createSchoolReview(CreateSchoolReviewRequest request, String uid) {
        SchoolEntity school = schoolRepository.findById(request.schoolId());
        if (school == null) throw new WebApplicationException("School not found", 404);

        String textToModerate = "Titre: " + request.title() + "\nAvis: " + request.content();
        ModerationResult moderation = moderationClient.moderate(school.getName(), textToModerate);

        if (moderation != null && "rejete".equals(moderation.category())) {
            return new CreateReviewReponse(null, "rejected", moderation.reason());
        }

        ReviewEntity.ReviewStatus status = resolveStatus(moderation);
        String rejectionReason = resolveRejectionReason(moderation);

        ReviewEntity review = new ReviewEntity();
        review.setUserId(uid);
        review.setType(ReviewEntity.ReviewType.school);
        review.setTitle(request.title());
        review.setDateStart(request.dateStart());
        review.setDateEnd(request.dateEnd());
        review.setRatingGlobal(1f);
        review.setContent(request.content());
        review.setAnonymous(request.anonymous());
        review.setStatus(status);
        review.setRejectionReason(rejectionReason);
        reviewRepository.persist(review);

        SchoolReview sr = new SchoolReview();
        sr.setReview(review);
        sr.setSchool(school);
        sr.setProgram(request.program());
        sr.setRatingCourses(request.ratingCourses());
        sr.setRatingJobMmarket(request.ratingJobMarket());
        sr.setRatingTeaching(request.ratingTeaching());
        sr.setRatingWorkload(request.ratingWorkload());
        sr.setRatingFaculty(request.ratingFaculty());
        schoolReviewRepository.persist(sr);

        schoolReviewRepository.updateSchoolReviewGlobalRating(review.getId());

        if (status == ReviewEntity.ReviewStatus.published) {
            schoolReviewRepository.recalculateSchoolStats(school.getId());
        }

        return new CreateReviewReponse(review.getId(), status.name(), rejectionReason);
    }

    @Transactional
    public CreateReviewReponse createInternshipReview(CreateInternshipReviewRequest request, String uid) {
        CompanyEntity company = companyRepository.findById(request.companyId());
        if (company == null) throw new WebApplicationException("Company not found", 404);

        SchoolEntity school = request.schoolId() != null ? schoolRepository.findById(request.schoolId()) : null;

        String textToModerate = "Titre: " + request.title() + "\nAvis: " + request.content();
        ModerationResult moderation = moderationClient.moderate(company.getName(), textToModerate);

        if (moderation != null && "rejete".equals(moderation.category())) {
            return new CreateReviewReponse(null, "rejected", moderation.reason());
        }

        ReviewEntity.ReviewStatus status = resolveStatus(moderation);
        String rejectionReason = resolveRejectionReason(moderation);

        ReviewEntity review = new ReviewEntity();
        review.setUserId(uid);
        review.setType(ReviewEntity.ReviewType.internship);
        review.setTitle(request.title());
        review.setDateStart(request.dateStart());
        review.setDateEnd(request.dateEnd());
        review.setRatingGlobal(1f);
        review.setContent(request.content());
        review.setAnonymous(request.anonymous());
        review.setStatus(status);
        review.setRejectionReason(rejectionReason);
        reviewRepository.persist(review);

        InternshipReview ir = new InternshipReview();
        ir.setReview(review);
        ir.setCompany(company);
        ir.setSchool(school);
        ir.setPosition(request.position());
        ir.setType(InternshipReview.InternshipType.valueOf(request.type()));
        ir.setDurationWeeks(request.durationWeeks());
        ir.setSearchDurationWeeks(request.searchDurationWeeks());
        ir.setRatingAtmosphere(request.ratingAtmosphere());
        ir.setRatingSupervision(request.ratingSupervision());
        ir.setRatingTasks(request.ratingTasks());
        if (request.salaryRange() != null) {
            ir.setSalaryRange(InternshipReview.SalaryRange.valueOf(request.salaryRange()));
        }
        internshipReviewRepository.persist(ir);

        internshipReviewRepository.updateInternshipReviewGlobalRating(review.getId());

        if (status == ReviewEntity.ReviewStatus.published) {
            internshipReviewRepository.recalculateCompanyStats(company.getId());
        }

        return new CreateReviewReponse(review.getId(), status.name(), rejectionReason);
    }

    @Transactional
    public void updateStatus(UUID id, String status, String reason) {
        ReviewEntity review = reviewRepository.findById(id);
        if (review == null) throw new WebApplicationException("Review not found", 404);

        ReviewEntity.ReviewStatus newStatus;
        try {
            newStatus = ReviewEntity.ReviewStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException("Invalid status", 400);
        }

        if (newStatus != ReviewEntity.ReviewStatus.published && newStatus != ReviewEntity.ReviewStatus.rejected) {
            throw new WebApplicationException("Status must be published or rejected", 400);
        }

        review.setStatus(newStatus);

        if (newStatus == ReviewEntity.ReviewStatus.published) {
            review.setRejectionReason(null);
            reviewRepository.persist(review);
            recalculateStats(review);
        } else {
            review.setRejectionReason(reason);
            reviewRepository.persist(review);
        }
    }

    private void recalculateStats(ReviewEntity review) {
        if (review.getType() == ReviewEntity.ReviewType.school) {
            SchoolReview sr = reviewRepository.getSchoolReview(review.getId());
            if (sr != null) recalculateSchoolStats(sr.getSchool().getId());
        } else {
            InternshipReview ir = reviewRepository.getInternshipReview(review.getId());
            if (ir != null) recalculateCompanyStats(ir.getCompany().getId());
        }
    }

    private void recalculateSchoolStats(UUID schoolId) {
        schoolReviewRepository.recalculateSchoolStats(schoolId);
    }

    private void recalculateCompanyStats(UUID companyId) {
        internshipReviewRepository.recalculateCompanyStats(companyId);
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

    private ReviewEntity.ReviewStatus resolveStatus(ModerationResult moderation) {
        if (moderation == null) return ReviewEntity.ReviewStatus.pending;
        if ("ok".equals(moderation.category())) return ReviewEntity.ReviewStatus.published;
        return ReviewEntity.ReviewStatus.pending;
    }

    private String resolveRejectionReason(ModerationResult moderation) {
        if (moderation == null) return MODERATION_UNAVAILABLE_REASON;
        if ("ok".equals(moderation.category())) return null;
        return moderation.reason();
    }

    @Transactional public void reportReview(UUID id, ReportRequest request, String uid) {
        ReviewEntity review = reviewRepository.findById(id);
        if (review == null) throw new WebApplicationException("Review not found", 404);

        ReportEntity report = new ReportEntity();
        report.setReporterId(uid);
        report.setReviewId(id);
        report.setReason(request.reason());
        reportRepository.persist(report);

        boolean wasPublished = review.getStatus() == ReviewEntity.ReviewStatus.published;
        review.setStatus(ReviewEntity.ReviewStatus.pending);
        review.setRejectionReason(request.reason());
        reviewRepository.persist(review);

        if (wasPublished) {
            recalculateStats(review);
        }
    }

    public List<PendingReviewResponse> getPendingReviews() {
        List<ReviewEntity> pending = reviewRepository.findPending();
        return pending.stream()
                .map(review -> new PendingReviewResponse(
                        review.getId(),
                        review.getTitle(),
                        review.getContent(),
                        resolveRealDisplayName(review.getUserId()),
                        reportRepository.countDistinctReporterByReviewId(review.getId())
                ))
                .toList();
    }

    private String resolveRealDisplayName(String userId) {
        if (userId == null) return "Anonyme";
        try {
            String name = FirebaseAuth.getInstance().getUser(userId).getDisplayName();
            return (name != null && !name.isBlank()) ? name : "Anonyme";
        } catch (Exception e) {
            return "Anonyme";
        }
    }
}