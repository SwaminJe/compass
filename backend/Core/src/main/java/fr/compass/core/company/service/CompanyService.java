package fr.compass.core.company.service;

import com.google.firebase.auth.FirebaseAuth;
import fr.compass.core.config.AuthService;
import fr.compass.core.company.dto.CompanyCardResponse;
import fr.compass.core.company.dto.CompanyDetailResponse;
import fr.compass.core.company.dto.CompanyRequestDto;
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
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@ApplicationScoped
public class CompanyService {
    @ConfigProperty(name = "compass.graph.url", defaultValue = "http://localhost:8081")
    String graphUrl;

    @Inject
    CompanyRepository companyRepository;

    @Inject
    IntershipReviewRepository intershipReviewRepository;

    @Inject
    ForumThreadRepository forumThreadRepository;

    @Inject
    ForumMessageRepository forumMessageRepository;

    @Inject
    AuthService authService;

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

    @Transactional
    public CompanyEntity createCompany(String authHeader, CompanyRequestDto dto) {
        authService.verifyAdmin(authHeader);

        CompanyEntity company = new CompanyEntity();
        company.setName(dto.name);
        company.setImage(dto.image);
        company.setCity(dto.city);
        company.setSector(dto.sector);
        company.setSiren(dto.siren);
        company.setDescription(dto.description);
        company.setKeyPoints(dto.keyPoints);
        company.setRatingAvg(0f);
        company.setReviewCount(0);
        company.setValidated(true);

        companyRepository.persist(company);

        syncToNeo4j(graphUrl + "/companies", "POST", company.getId().toString(), company.getName(), company.getRatingAvg(), company.getReviewCount(), authHeader);

        return company;
    }

    @Transactional
    public CompanyEntity updateCompany(UUID id, String authHeader, CompanyRequestDto dto) {
        authService.verifyAdmin(authHeader);

        CompanyEntity company = companyRepository.findById(id);
        if (company == null) {
            throw new WebApplicationException("Company not found", 404);
        }

        if (dto.name != null) company.setName(dto.name);
        if (dto.image != null) company.setImage(dto.image);
        if (dto.city != null) company.setCity(dto.city);
        if (dto.sector != null) company.setSector(dto.sector);
        if (dto.siren != null) company.setSiren(dto.siren);
        if (dto.description != null) company.setDescription(dto.description);
        if (dto.keyPoints != null) company.setKeyPoints(dto.keyPoints);

        syncToNeo4j(graphUrl + "/companies/" + company.getId(), "PATCH", company.getId().toString(), company.getName(), company.getRatingAvg(), company.getReviewCount(), authHeader);

        return company;
    }

    @Transactional
    public void deleteCompany(UUID id, String authHeader) {
        authService.verifyAdmin(authHeader);

        CompanyEntity company = companyRepository.findById(id);
        if (company == null) {
            throw new WebApplicationException("Company not found", 404);
        }
        companyRepository.delete(company);

        syncToNeo4j(graphUrl + "/companies/" + id, "DELETE", id.toString(), null, null, null, authHeader);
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