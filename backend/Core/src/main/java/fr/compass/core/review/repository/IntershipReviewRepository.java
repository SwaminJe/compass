package fr.compass.core.review.repository;

import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class IntershipReviewRepository implements PanacheRepositoryBase<InternshipReview, UUID> {
    @ConfigProperty(name = "compass.graph.url", defaultValue = "http://localhost:8081")
    String graphUrl;


    @Inject
    EntityManager em;

    @Inject
    JsonWebToken jwt;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<InternshipReview> findByCompanyId(UUID companyId) {
        return list("company.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                companyId, ReviewEntity.ReviewStatus.published);
    }

    public List<InternshipReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                schoolId, ReviewEntity.ReviewStatus.published);
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findByCompanyIdPaged(UUID companyId, int page, int size) {
        String sql = """
                SELECT r.id, r.title, r.rating_global, r.user_id, r.anonymous, r.created_at, 'internship' as type
                FROM reviews r
                JOIN internship_reviews ir ON ir.review_id = r.id
                WHERE ir.company_id = :companyId AND r.status = 'published'
                ORDER BY r.created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        return em.createNativeQuery(sql)
                .setParameter("companyId", companyId)
                .setParameter("limit", size + 1)
                .setParameter("offset", page * size)
                .getResultList();
    }

    public void updateInternshipReviewGlobalRating(UUID reviewId) {
        em.createNativeQuery("""
                UPDATE reviews r SET
                    rating_global = (
                        SELECT (
                            COALESCE(ir.rating_atmosphere, 0) +
                            COALESCE(ir.rating_supervision, 0) +
                            COALESCE(ir.rating_tasks, 0)
                        ) / 3.0
                        FROM internship_reviews ir
                        WHERE ir.review_id = :reviewId
                    )
                WHERE r.id = :reviewId
                """)
                .setParameter("reviewId", reviewId)
                .executeUpdate();
    }

    public void recalculateCompanyStats(UUID companyId) {
        em.createNativeQuery("""
                UPDATE companies c SET
                    rating_avg = COALESCE((
                        SELECT AVG(r.rating_global)
                        FROM reviews r
                        JOIN internship_reviews ir ON ir.review_id = r.id
                        WHERE ir.company_id = :companyId AND r.status = 'published'
                    ), 0),
                    review_count = (
                        SELECT COUNT(*)
                        FROM reviews r
                        JOIN internship_reviews ir ON ir.review_id = r.id
                        WHERE ir.company_id = :companyId AND r.status = 'published'
                    ),
                    rating_atmosphere_avg = COALESCE((
                        SELECT AVG(ir.rating_atmosphere)
                        FROM internship_reviews ir
                        JOIN reviews r ON r.id = ir.review_id
                        WHERE ir.company_id = :companyId AND r.status = 'published'
                    ), 0),
                    rating_supervision_avg = COALESCE((
                        SELECT AVG(ir.rating_supervision)
                        FROM internship_reviews ir
                        JOIN reviews r ON r.id = ir.review_id
                        WHERE ir.company_id = :companyId AND r.status = 'published'
                    ), 0),
                    rating_tasks_avg = COALESCE((
                        SELECT AVG(ir.rating_tasks)
                        FROM internship_reviews ir
                        JOIN reviews r ON r.id = ir.review_id
                        WHERE ir.company_id = :companyId AND r.status = 'published'
                    ), 0)
                WHERE c.id = :companyId
                """)
                .setParameter("companyId", companyId)
                .executeUpdate();

        Object[] stats = (Object[]) em.createNativeQuery("""
                SELECT rating_avg, review_count, name FROM companies WHERE id = :companyId
                """)
                .setParameter("companyId", companyId)
                .getSingleResult();

        Float ratingAvg = ((Number) stats[0]).floatValue();
        Integer reviewCount = ((Number) stats[1]).intValue();
        String name = (String) stats[2];

        String jsonPayload = String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"ratingAvg\":%s,\"reviewCount\":%d}",
                companyId, name.replace("\"", "\\\""), ratingAvg, reviewCount
        );

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(graphUrl + "/companies/" + companyId + "/stats"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonPayload));

            if (jwt.getRawToken() != null) {
                requestBuilder.header("Authorization", "Bearer " + jwt.getRawToken());
            }

            HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 300) {
                System.err.println("Failed to sync Neo4j company " + companyId + " (Status: " + response.statusCode() + "): " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Failed to sync Neo4j company " + companyId + ": " + e.getMessage());
        }
    }
}