package fr.compass.core.school.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.config.AuthService;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.SchoolReviewRepository;
import fr.compass.core.school.dto.SchoolCardResponse;
import fr.compass.core.school.dto.SchoolDetailReponse;
import fr.compass.core.school.dto.SchoolRequestDto;
import fr.compass.core.school.dto.SchoolReviewSummary;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.school.repository.SchoolRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@ApplicationScoped
public class SchoolService {
    @ConfigProperty(name = "compass.graph.url", defaultValue = "http://localhost:8081")
    String graphUrl;

    @Inject
    SchoolRepository schoolRepository;

    @Inject
    SchoolReviewRepository schoolReviewRepository;

    @Inject
    ForumThreadRepository forumThreadRepository;

    @Inject
    ForumMessageRepository forumMessageRepository;

    @Inject
    AuthService authService;

    @Transactional
    public SchoolCardResponse getCard(UUID id) {
        SchoolEntity school = schoolRepository.findById(id);
        if (school == null) {
            throw new WebApplicationException("School not found", 404);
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
            throw new WebApplicationException("School not found", 404);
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

    @Transactional
    public SchoolEntity createSchool(String authHeader, SchoolRequestDto dto) {
        authService.verifyAdmin(authHeader);

        SchoolEntity school = new SchoolEntity();
        school.setName(dto.name);
        school.setImage(dto.image);
        school.setCity(dto.city);
        school.setDomains(dto.domains);
        school.setDescription(dto.description);
        school.setKeyPoints(dto.keyPoints);
        school.setRatingAvg(0f);
        school.setReviewCount(0);

        schoolRepository.persist(school);

        syncToNeo4j(graphUrl + "/schools", "POST", school.getId().toString(), school.getName(), school.getRatingAvg(), school.getReviewCount(), authHeader);

        return school;
    }

    @Transactional
    public SchoolEntity updateSchool(UUID id, String authHeader, SchoolRequestDto dto) {
        authService.verifyAdmin(authHeader);

        SchoolEntity school = schoolRepository.findById(id);
        if (school == null) {
            throw new WebApplicationException("School not found", 404);
        }

        if (dto.name != null) school.setName(dto.name);
        if (dto.image != null) school.setImage(dto.image);
        if (dto.city != null) school.setCity(dto.city);
        if (dto.domains != null) school.setDomains(dto.domains);
        if (dto.description != null) school.setDescription(dto.description);
        if (dto.keyPoints != null) school.setKeyPoints(dto.keyPoints);

        syncToNeo4j(graphUrl + "/schools/" + school.getId(), "PATCH", school.getId().toString(), school.getName(), school.getRatingAvg(), school.getReviewCount(), authHeader);

        return school;
    }

    @Transactional
    public void deleteSchool(UUID id, String authHeader) {
        authService.verifyAdmin(authHeader);

        SchoolEntity school = schoolRepository.findById(id);
        if (school == null) {
            throw new WebApplicationException("School not found", 404);
        }
        schoolRepository.delete(school);

        syncToNeo4j(graphUrl + "/schools/" + id, "DELETE", id.toString(), null, null, null, authHeader);
    }

    private void syncToNeo4j(String urlString, String method, String id, String name, Float ratingAvg, Integer reviewCount, String authHeader) {
        try {
            String jsonPayload = "DELETE".equalsIgnoreCase(method) ? "{}" : String.format(Locale.US, "{\"id\":\"%s\",\"name\":\"%s\",\"ratingAvg\":%f,\"reviewCount\":%d}",
                    id, name, ratingAvg != null ? ratingAvg : 0f, reviewCount != null ? reviewCount : 0);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(urlString))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");

            if ("DELETE".equalsIgnoreCase(method)) {
                requestBuilder.DELETE();
            } else {
                requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(jsonPayload));
            }

            if (authHeader != null) {
                requestBuilder.header("Authorization", authHeader);
            }

            HttpResponse<String> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 300) {
                System.err.println("Failed to sync Neo4j entity " + id + " (Status: " + response.statusCode() + ")");
            }
        } catch (Exception e) {
            System.err.println("Failed to sync Neo4j entity " + id + ": " + e.getMessage());
        }
    }

    public String getDisplayName(String userId, boolean anonymous) {
        if (anonymous) {
            return "Anonymous";
        }
        try {
            return FirebaseAuth.getInstance().getUser(userId).getDisplayName();
        } catch (Exception e) {
            return "User";
        }
    }
}