package fr.compass.core.review.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.compass.core.review.dto.ModerationResult;
import jakarta.enterprise.context.ApplicationScoped;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@ApplicationScoped
public class ModerationClient {
    private static final String MODERATION_URL = "http://localhost:8083/moderation/review";
    private static final String FORUM_MODERATION_URL = "http://localhost:8083/moderation/forum";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ModerationResult moderate(String schoolOrCompany, String review) {
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "schoolOrCompany", schoolOrCompany,
                    "review", review
            ));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(MODERATION_URL))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() >= 300) {
                return null;
            }

            JsonNode root = objectMapper.readTree(httpResponse.body());
            String category = root.path("category").asText();
            String reason = root.path("reason").asText();
            return new ModerationResult(category, reason);
        } catch (Exception e) {
            return null;
        }
    }

    public ModerationResult moderateForum(String schoolOrCompany, String message) {
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "schoolOrCompany", schoolOrCompany,
                    "message", message
            ));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(FORUM_MODERATION_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() >= 300) {
                return null;
            }

            JsonNode root = objectMapper.readTree(httpResponse.body());
            String category = root.path("category").asText();
            String reason = root.path("reason").asText();
            return new ModerationResult(category, reason);
        } catch (Exception e) {
            return null;
        }
    }
}
