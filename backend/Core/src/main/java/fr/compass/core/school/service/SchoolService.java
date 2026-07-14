package fr.compass.core.school.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.SchoolReviewRepository;
import fr.compass.core.school.dto.SchoolCardResponse;
import fr.compass.core.school.dto.SchoolDetailReponse;
import fr.compass.core.school.dto.SchoolReviewSummary;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.school.repository.SchoolRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import lombok.ToString;
import org.checkerframework.common.value.qual.IntRangeFromGTENegativeOne;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SchoolService {
    @Inject
    SchoolRepository schoolRepository;

    @Inject
    SchoolReviewRepository schoolReviewRepository;

    @Inject
    ForumThreadRepository forumThreadRepository;

    @Inject
    ForumMessageRepository forumMessageRepository;

    @Transactional
    public SchoolCardResponse getCard(UUID id) {
        SchoolEntity school = schoolRepository.findById(id);
        if (school == null) {
            throw  new WebApplicationException("School not found", 404);
        }
        return SchoolCardResponse.builder()
                .id(school.getId())
                .name(school.getName())
                .image(school.getImage())
                .city(school.getCity())
                .domains(school.getDomains())
                .keyPoints(school.getKeyPoints())
                .description(school.getDescription())
                .ratingAvg(school.getRatingAvg())
                .reviewCount(school.getReviewCount())
                .ratingCourses(school.getRatingCoursesAvg())
                .ratingJobMarket(school.getRatingJobMarketAvg())
                .ratingTeaching(school.getRatingTeachingAvg())
                .ratingWorkload(school.getRatingWorkloadAvg())
                .ratingFaculty(school.getRatingFacultyAvg())
                .build();
    }

    @Transactional
    public SchoolDetailReponse getDetail(UUID id) {
        SchoolEntity school = schoolRepository.findById(id);
        if (school == null) {
            throw  new WebApplicationException("School not found", 404);
        }

        List<SchoolReview> reviews = schoolReviewRepository.findBySchoolId(id);

        List<SchoolReviewSummary> reviewSummaries = reviews.stream()
                .filter(r -> r.getReview().getStatus() == ReviewEntity.ReviewStatus.published)
                .map(r -> SchoolReviewSummary.builder()
                        .id(r.getReview().getId())
                        .userId(r.getReview().getAnonymous() ? null : r.getReview().getUserId())
                        .displayName(getDisplayName(r.getReview().getUserId(), r.getReview().getAnonymous()))
                        .program(r.getProgram())
                        .ratingGlobal(r.getReview().getRatingGlobal())
                        .content(r.getReview().getContent())
                        .build())
                .toList();

        List<ForumThreadEntity> threads = forumThreadRepository.findBySchoolId(id);
        List<ForumThreadSummary> forumSummaries = threads.stream()
                .map(t -> ForumThreadSummary.builder()
                        .id(t.getId())
                        .userId(t.getUserId())
                        .displayName(getDisplayName(t.getUserId(), false))
                        .title(t.getTitle())
                        .messageCount(forumMessageRepository.findByThreadId(t.getId()).size())
                        .build())
                .toList();

        return SchoolDetailReponse.builder()
                .id(school.getId())
                .name(school.getName())
                .image(school.getImage())
                .city(school.getCity())
                .domains(school.getDomains())
                .keyPoints(school.getKeyPoints())
                .description(school.getDescription())
                .ratingAvg(school.getRatingAvg())
                .reviewCount(school.getReviewCount())
                .ratingCourses(school.getRatingCoursesAvg())
                .ratingJobMarket(school.getRatingJobMarketAvg())
                .ratingTeaching(school.getRatingTeachingAvg())
                .ratingWorkload(school.getRatingWorkloadAvg())
                .ratingFaculty(school.getRatingFacultyAvg())
                .reviews(reviewSummaries)
                .forum(forumSummaries)
                .build();
    }

    private String getDisplayName(String userId, boolean anonymous) {
        if (anonymous) {
            return "Anonyme";
        }
        try {
            return FirebaseAuth.getInstance().getUser(userId).getDisplayName();
        } catch (Exception e) {
            return null;
        }
    }
}
