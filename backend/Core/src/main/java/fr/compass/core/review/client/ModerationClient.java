package fr.compass.core.review.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.compass.core.review.dto.ModerationResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@ApplicationScoped
public class ModerationClient {
    @ConfigProperty(name = "compass.moderation.url", defaultValue = "http://localhost:8083")
    String moderationUrl;

    // When enabled, the Moderation service is not called and every review, thread and message is approved.
    @ConfigProperty(name = "compass.moderation.auto-approve", defaultValue = "false")
    boolean autoApprove;

    private static final ModerationResult AUTO_APPROVED = new ModerationResult("ok", null);

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ModerationResult moderate(String schoolOrCompany, String review) {
        if (autoApprove) {
            return AUTO_APPROVED;
        }
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "schoolOrCompany", schoolOrCompany,
                    "review", review
            ));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(moderationUrl + "/moderation/review"))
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
        if (autoApprove) {
            return AUTO_APPROVED;
        }
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "schoolOrCompany", schoolOrCompany,
                    "message", message
            ));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(moderationUrl + "/moderation/forum"))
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
