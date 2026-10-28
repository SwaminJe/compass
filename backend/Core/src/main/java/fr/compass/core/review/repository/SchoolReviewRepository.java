package fr.compass.core.review.repository;

import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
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
public class SchoolReviewRepository implements PanacheRepositoryBase<SchoolReview, UUID> {
    @ConfigProperty(name = "compass.graph.url", defaultValue = "http://localhost:8081")
    String graphUrl;


    @Inject
    EntityManager em;

    @Inject
    JsonWebToken jwt;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<SchoolReview> findBySchoolId(UUID schoolId) {
        return list("school.id = ?1 AND review.status = ?2 ORDER BY review.createdAt DESC",
                schoolId, ReviewEntity.ReviewStatus.published);
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findAllBySchoolIdPaged(UUID schoolId, int page, int size) {
        String sql = """
                SELECT r.id, r.title, r.rating_global, r.user_id, r.anonymous, r.created_at, 'school' as type
                FROM reviews r
                JOIN school_reviews sr ON sr.review_id = r.id
                WHERE sr.school_id = :schoolId AND r.status = 'published'
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        return em.createNativeQuery(sql)
                .setParameter("schoolId", schoolId)
                .setParameter("limit", size + 1)
                .setParameter("offset", page * size)
                .getResultList();
    }

    public void updateSchoolReviewGlobalRating(UUID reviewId) {
        em.createNativeQuery("""
                UPDATE reviews r SET
                    rating_global = (
                        SELECT (
                            COALESCE(sr.rating_courses, 0) +
                            COALESCE(sr.rating_job_market, 0) +
                            COALESCE(sr.rating_teaching, 0) +
                            COALESCE(sr.rating_workload, 0) +
                            COALESCE(sr.rating_faculty, 0)
                        ) / 5.0
                        FROM school_reviews sr
                        WHERE sr.review_id = :reviewId
                    )
                WHERE r.id = :reviewId
                """)
                .setParameter("reviewId", reviewId)
                .executeUpdate();
    }

    public void recalculateSchoolStats(UUID schoolId) {
        em.createNativeQuery("""
                UPDATE schools s SET
                    rating_avg = COALESCE((
                        SELECT AVG(r.rating_global)
                        FROM reviews r
                        JOIN school_reviews sr ON sr.review_id = r.id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    review_count = (
                        SELECT COUNT(*)
                        FROM reviews r
                        JOIN school_reviews sr ON sr.review_id = r.id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ),
                    rating_courses_avg = COALESCE((
                        SELECT AVG(sr.rating_courses)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_job_market_avg = COALESCE((
                        SELECT AVG(sr.rating_job_market)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_teaching_avg = COALESCE((
                        SELECT AVG(sr.rating_teaching)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_workload_avg = COALESCE((
                        SELECT AVG(sr.rating_workload)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0),
                    rating_faculty_avg = COALESCE((
                        SELECT AVG(sr.rating_faculty)
                        FROM school_reviews sr
                        JOIN reviews r ON r.id = sr.review_id
                        WHERE sr.school_id = :schoolId AND r.status = 'published'
                    ), 0)
                WHERE s.id = :schoolId
                """)
                .setParameter("schoolId", schoolId)
                .executeUpdate();

        Object[] stats = (Object[]) em.createNativeQuery("""
                SELECT rating_avg, review_count, name FROM schools WHERE id = :schoolId
                """)
                .setParameter("schoolId", schoolId)
                .getSingleResult();

        Float ratingAvg = ((Number) stats[0]).floatValue();
        Integer reviewCount = ((Number) stats[1]).intValue();
        String name = (String) stats[2];

        String jsonPayload = String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"ratingAvg\":%s,\"reviewCount\":%d}",
                schoolId, name.replace("\"", "\\\""), ratingAvg, reviewCount
        );

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(graphUrl + "/schools/" + schoolId + "/stats"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonPayload));

            if (jwt.getRawToken() != null) {
                requestBuilder.header("Authorization", "Bearer " + jwt.getRawToken());
            }

            HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 300) {
                System.err.println("Failed to sync Neo4j school " + schoolId + " (Status: " + response.statusCode() + "): " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Failed to sync Neo4j school " + schoolId + ": " + e.getMessage());
        }
    }
}