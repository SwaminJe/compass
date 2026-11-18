package fr.compass.core.review.service;

import com.google.firebase.auth.*;
import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.company.repository.CompanyRepository;
import fr.compass.core.review.client.GraphClient;
import fr.compass.core.user.service.DisplayNameService;
import fr.compass.core.user.service.UserRoleService;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class ReviewService {

    private static final String MODERATION_UNAVAILABLE_REASON = "Modération automatique indisponible, revue manuelle nécessaire.";
    private static final int REPORT_THRESHOLD = 3;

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
    GraphClient graphClient;

    @Inject
    DisplayNameService displayNameService;

    @Inject
    UserRoleService userRoleService;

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
                    review.getId(), review.getTitle(), Objects.equals(displayName, "Anonymous") ? null : review.getUserId(), displayName, "school",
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
                review.getId(), review.getTitle(), Objects.equals(displayName, "Anonymous") ? null : review.getUserId(), displayName, "internship",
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
    public CreateReviewReponse createSchoolReview(CreateSchoolReviewRequest request, String uid, String authHeader) {
        SchoolEntity school = schoolRepository.findById(request.schoolId());
        if (school == null) throw new WebApplicationException("School not found", 404);

        String textToModerate = "Titre: " + request.title() + "\nAvis: " + request.content();
        ModerationResult moderation = moderationClient.moderate(school.getName(), textToModerate);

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
        review.setPendingSince(status == ReviewEntity.ReviewStatus.pending ? LocalDateTime.now() : null);
        review.setRejectionReason(rejectionReason);
        review.setAiDecision(resolveAiDecision(moderation));
        review.setAiDecisionAt(resolveAiDecisionAt(moderation));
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
            recalculateSchoolStats(school.getId(), authHeader);
        }

        return new CreateReviewReponse(review.getId(), status.name(), rejectionReason);
    }

    @Transactional
    public CreateReviewReponse createInternshipReview(CreateInternshipReviewRequest request, String uid, String authHeader) {
        CompanyEntity company = companyRepository.findById(request.companyId());
        if (company == null) throw new WebApplicationException("Company not found", 404);

        SchoolEntity school = request.schoolId() != null ? schoolRepository.findById(request.schoolId()) : null;

        String textToModerate = "Titre: " + request.title() + "\nAvis: " + request.content();
        ModerationResult moderation = moderationClient.moderate(company.getName(), textToModerate);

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
        review.setPendingSince(status == ReviewEntity.ReviewStatus.pending ? LocalDateTime.now() : null);
        review.setRejectionReason(rejectionReason);
        review.setAiDecision(resolveAiDecision(moderation));
        review.setAiDecisionAt(resolveAiDecisionAt(moderation));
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
            recalculateCompanyStats(company.getId(), authHeader);
        }

        return new CreateReviewReponse(review.getId(), status.name(), rejectionReason);
    }

    @Transactional
    public void updateStatus(UUID id, String status, String reason, String authHeader) {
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

        boolean wasPublished = review.getStatus() == ReviewEntity.ReviewStatus.published;
        if (review.getStatus() == ReviewEntity.ReviewStatus.pending) {
            review.setAdminDecisionAt(LocalDateTime.now());
        }
        review.setStatus(newStatus);

        if (newStatus == ReviewEntity.ReviewStatus.published) {
            review.setRejectionReason(null);
            reviewRepository.persist(review);
            reportRepository.deleteByReviewId(id);
            recalculateStats(review, authHeader);
        } else {
            review.setRejectionReason(reason);
            reviewRepository.persist(review);
            if (wasPublished) {
                recalculateStats(review, authHeader);
            }
        }
    }

    @Transactional
    public void reportReview(UUID id, ReportRequest request, String uid, String authHeader) {
        ReviewEntity review = reviewRepository.findById(id);
        if (review == null) throw new WebApplicationException("Review not found", 404);

        ReportEntity report = new ReportEntity();
        report.setReporterId(uid);
        report.setReviewId(id);
        report.setReason(request.reason());
        reportRepository.persist(report);

        if (review.getStatus() != ReviewEntity.ReviewStatus.published) {
            return;
        }

        long distinctReporters = reportRepository.countDistinctReporterByReviewId(id);
        if (distinctReporters >= REPORT_THRESHOLD) {
            review.setStatus(ReviewEntity.ReviewStatus.pending);
            review.setPendingSince(LocalDateTime.now());
            review.setRejectionReason(request.reason());
            reviewRepository.persist(review);
            recalculateStats(review, authHeader);
        }
    }

    public PagedModeratedReviewResponse getPendingReviews(int page, int size) {
        return getModeratedReviews(ReviewEntity.ReviewStatus.pending, page, size);
    }

    public PagedModeratedReviewResponse getRejectedReviews(int page, int size) {
        return getModeratedReviews(ReviewEntity.ReviewStatus.rejected, page, size);
    }

    private PagedModeratedReviewResponse getModeratedReviews(ReviewEntity.ReviewStatus status, int page, int size) {
        List<ReviewEntity> rows = reviewRepository.findByStatusPaged(status, page, size);
        boolean hasNext = rows.size() > size;
        List<ReviewEntity> slice = hasNext ? rows.subList(0, size) : rows;

        List<UUID> reviewIds = slice.stream().map(ReviewEntity::getId).toList();
        Map<UUID, List<ReportEntity>> reportsByReview = reportRepository.findByReviewIds(reviewIds).stream()
                .collect(Collectors.groupingBy(ReportEntity::getReviewId));

        List<String> userIds = slice.stream().map(ReviewEntity::getUserId).toList();
        Map<String, String> displayNames = displayNameService.resolve(userIds);
        Set<String> bannedUids = userRoleService.bannedAmong(userIds);

        List<PendingReviewResponse> items = slice.stream()
                .map(review -> toModeratedReviewResponse(
                        review,
                        reportsByReview.getOrDefault(review.getId(), List.of()),
                        displayNames,
                        bannedUids))
                .toList();

        return new PagedModeratedReviewResponse(items, hasNext);
    }

    private PendingReviewResponse toModeratedReviewResponse(ReviewEntity review, List<ReportEntity> reports, Map<String, String> displayNames, Set<String> bannedUids) {
        long reportCount = reports.stream().map(ReportEntity::getReporterId).distinct().count();
        List<String> reportReasons = reports.stream().map(ReportEntity::getReason).toList();
        String authorName = review.getUserId() != null
                ? displayNames.getOrDefault(review.getUserId(), "Anonymous")
                : "Anonymous";

        return new PendingReviewResponse(
                review.getId(),
                review.getTitle(),
                review.getContent(),
                authorName,
                review.getUserId(),
                bannedUids.contains(review.getUserId()),
                reportCount,
                resolveEstablishmentName(review),
                review.getType().name(),
                review.getRejectionReason(),
                review.getAiDecision() != null ? review.getAiDecision().name() : null,
                reportReasons
        );
    }

    private String resolveEstablishmentName(ReviewEntity review) {
        if (review.getType() == ReviewEntity.ReviewType.school) {
            SchoolReview sr = reviewRepository.getSchoolReview(review.getId());
            return sr != null ? sr.getSchool().getName() : null;
        } else {
            InternshipReview ir = reviewRepository.getInternshipReview(review.getId());
            return ir != null ? ir.getCompany().getName() : null;
        }
    }

    private void recalculateStats(ReviewEntity review, String authHeader) {
        if (review.getType() == ReviewEntity.ReviewType.school) {
            SchoolReview sr = reviewRepository.getSchoolReview(review.getId());
            if (sr != null) recalculateSchoolStats(sr.getSchool().getId(), authHeader);
        } else {
            InternshipReview ir = reviewRepository.getInternshipReview(review.getId());
            if (ir != null) recalculateCompanyStats(ir.getCompany().getId(), authHeader);
        }
    }

    // Recomputes the school averages from its published reviews and pushes them to the graph.
    public void recalculateSchoolStats(UUID schoolId, String authHeader) {
        schoolReviewRepository.recalculateSchoolStats(schoolId);
        SchoolEntity school = schoolRepository.findById(schoolId);
        if (school == null) return;
        schoolRepository.getEntityManager().refresh(school);
        graphClient.updateSchoolStats(schoolId, school.getRatingAvg(), school.getReviewCount(), authHeader);
    }

    // Recomputes the company averages from its published reviews and pushes them to the graph.
    public void recalculateCompanyStats(UUID companyId, String authHeader) {
        internshipReviewRepository.recalculateCompanyStats(companyId);
        CompanyEntity company = companyRepository.findById(companyId);
        if (company == null) return;
        companyRepository.getEntityManager().refresh(company);
        graphClient.updateCompanyStats(companyId, company.getRatingAvg(), company.getReviewCount(), authHeader);
    }

    private PagedReviewResponse toPagedResponse(List<Object[]> rows, int size) {
        boolean hasNext = rows.size() > size;
        List<Object[]> slice = hasNext ? rows.subList(0, size) : rows;

        // One Firebase lookup for the whole page instead of one per review.
        Map<String, String> names = displayNameService.resolve(slice.stream()
                .filter(row -> !Boolean.TRUE.equals(row[4]))
                .map(row -> (String) row[3])
                .toList());

        List<ReviewCardResponse> items = new ArrayList<>();
        for (Object[] row : slice) {
            UUID id = (UUID) row[0];
            String title = (String) row[1];
            Float ratingGlobal = ((Number) row[2]).floatValue();
            String userId = (String) row[3];
            Boolean anonymous = (Boolean) row[4];
            String type = (String) row[6];
            String displayName = DisplayNameService.nameFor(names, userId, anonymous);
            items.add(new ReviewCardResponse(id, title, ratingGlobal, displayName, type));
        }

        return new PagedReviewResponse(items, hasNext);
    }

    private String resolveDisplayName(ReviewEntity review) {
        return resolveDisplayNameFromFields(review.getAnonymous(), review.getUserId());
    }

    private String resolveDisplayNameFromFields(Boolean anonymous, String userId) {
        return displayNameService.displayName(userId, anonymous);
    }

    private ReviewEntity.ReviewStatus resolveStatus(ModerationResult moderation) {
        if (moderation == null) return ReviewEntity.ReviewStatus.pending;
        return switch (moderation.category()) {
            case "ok" -> ReviewEntity.ReviewStatus.published;
            case "rejete" -> ReviewEntity.ReviewStatus.rejected;
            default -> ReviewEntity.ReviewStatus.pending;
        };
    }

    private String resolveRejectionReason(ModerationResult moderation) {
        if (moderation == null) return MODERATION_UNAVAILABLE_REASON;
        if ("ok".equals(moderation.category())) return null;
        return moderation.reason();
    }

    private ReviewEntity.AiDecision resolveAiDecision(ModerationResult moderation) {
        if (moderation == null) return null;
        return ReviewEntity.AiDecision.valueOf(moderation.category());
    }

    private LocalDateTime resolveAiDecisionAt(ModerationResult moderation) {
        return moderation != null ? LocalDateTime.now() : null;
    }

    public ReviewModerationStatsResponse getModerationStats() {
        double avgTime = reviewRepository.getAverageDecisionTimeSeconds();
        double avgAdminTime = reviewRepository.getAverageAdminDecisionTimeSeconds();
        long aiValidatedCount = reviewRepository.countByAiDecision(ReviewEntity.AiDecision.ok);
        long incertainTotalCount = reviewRepository.countByAiDecision(ReviewEntity.AiDecision.incertain);
        long incertainValidatedCount = reviewRepository.countByAiDecisionAndStatus(
                ReviewEntity.AiDecision.incertain, ReviewEntity.ReviewStatus.published);

        return new ReviewModerationStatsResponse(avgTime, avgAdminTime, aiValidatedCount, incertainValidatedCount, incertainTotalCount);
    }
}