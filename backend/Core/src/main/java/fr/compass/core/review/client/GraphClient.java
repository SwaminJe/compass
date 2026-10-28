package fr.compass.core.review.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class GraphClient {
    @ConfigProperty(name = "compass.graph.url", defaultValue = "http://localhost:8081")
    String graphUrl;

    private static final Logger LOG = Logger.getLogger(GraphClient.class);

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void updateSchoolStats(UUID schoolId, Float ratingAvg, Integer reviewCount, String authHeader) {
        updateStats(graphUrl + "/schools/" + schoolId + "/stats", schoolId, ratingAvg, reviewCount, authHeader);
    }

    public void updateCompanyStats(UUID companyId, Float ratingAvg, Integer reviewCount, String authHeader) {
        updateStats(graphUrl + "/companies/" + companyId + "/stats", companyId, ratingAvg, reviewCount, authHeader);
    }

    private void updateStats(String url, UUID id, Float ratingAvg, Integer reviewCount, String authHeader) {
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "ratingAvg", ratingAvg != null ? ratingAvg : 0f,
                    "reviewCount", reviewCount != null ? reviewCount : 0
            ));

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody));

            if (authHeader != null) {
                requestBuilder.header("Authorization", authHeader);
            }

            HttpResponse<String> httpResponse = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() >= 300) {
                LOG.warnf("Failed to sync graph stats for %s (status %d)", id, httpResponse.statusCode());
            }
        } catch (Exception e) {
            LOG.warnf("Failed to sync graph stats for %s: %s", id, e.getMessage());
        }
    }
}
