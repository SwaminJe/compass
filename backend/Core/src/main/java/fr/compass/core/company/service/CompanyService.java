package fr.compass.core.company.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.company.dto.CompanyCardResponse;
import fr.compass.core.company.dto.CompanyDetailResponse;
import fr.compass.core.company.dto.InternshipReviewSummary;
import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.company.repository.CompanyRepository;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.repository.IntershipReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CompanyService {
    @Inject
    CompanyRepository companyRepository;

    @Inject
    IntershipReviewRepository intershipReviewRepository;

    @Inject
    ForumThreadRepository forumThreadRepository;

    @Inject
    ForumMessageRepository forumMessageRepository;

    @Transactional
    public CompanyCardResponse getCard(UUID id) {
        CompanyEntity company = companyRepository.findById(id);
        if (company == null) {
            throw new WebApplicationException("Company not found", 404);
        }
        return CompanyCardResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .image(company.getImage())
                .city(company.getCity())
                .sector(company.getSector())
                .keyPoints(company.getKeyPoints())
                .description(company.getDescription())
                .ratingAvg(company.getRatingAvg())
                .reviewCount(company.getReviewCount())
                .ratingAtmosphere(company.getRatingAtmosphereAvg())
                .ratingSupervision(company.getRatingSupervisionAvg())
                .ratingTasks(company.getRatingTasksAvg())
                .build();
    }

    @Transactional
    public CompanyDetailResponse getDetail(UUID id) {
        CompanyEntity company = companyRepository.findById(id);
        if (company == null) {
            throw new WebApplicationException("Company not found", 404);
        }

        List<InternshipReview> reviews = intershipReviewRepository.findByCompanyId(id);

        List<InternshipReviewSummary> reviewSummaries = reviews.stream()
                .filter(r -> r.getReview().getStatus() == ReviewEntity.ReviewStatus.published)
                .map(r -> InternshipReviewSummary.builder()
                        .id(r.getReview().getId())
                        .userId(r.getReview().getAnonymous() ? null : r.getReview().getUserId())
                        .displayName(getDisplayName(r.getReview().getUserId(), r.getReview().getAnonymous()))
                        .position(r.getPosition())
                        .type(r.getType())
                        .ratingGlobal(r.getReview().getRatingGlobal())
                        .content(r.getReview().getContent())
                        .build())
                .toList();

        List<ForumThreadEntity> threads = forumThreadRepository.findByCompanyId(id);
        List<ForumThreadSummary> forumSummaries = threads.stream()
                .map(t -> ForumThreadSummary.builder()
                        .id(t.getId())
                        .userId(t.getUserId())
                        .displayName(getDisplayName(t.getUserId(), false))
                        .title(t.getTitle())
                        .messageCount(forumMessageRepository.findByThreadId(t.getId()).size())
                        .build())
                .toList();

        return CompanyDetailResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .image(company.getImage())
                .city(company.getCity())
                .sector(company.getSector())
                .keyPoints(company.getKeyPoints())
                .description(company.getDescription())
                .ratingAvg(company.getRatingAvg())
                .reviewCount(company.getReviewCount())
                .ratingAtmosphere(company.getRatingAtmosphereAvg())
                .ratingSupervision(company.getRatingSupervisionAvg())
                .ratingTasks(company.getRatingTasksAvg())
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
