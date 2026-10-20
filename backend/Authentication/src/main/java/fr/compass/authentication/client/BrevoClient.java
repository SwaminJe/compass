package fr.compass.authentication.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class BrevoClient {
    private static final Logger LOG = Logger.getLogger(BrevoClient.class);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @ConfigProperty(name = "mail.enabled")
    boolean enabled;

    @ConfigProperty(name = "mail.brevo.api-key")
    Optional<String> apiKey;

    @ConfigProperty(name = "mail.brevo.url")
    String url;

    @ConfigProperty(name = "mail.brevo.sandbox")
    boolean sandbox;

    @ConfigProperty(name = "mail.sender.email")
    Optional<String> senderEmail;

    @ConfigProperty(name = "mail.sender.name")
    String senderName;

    @ConfigProperty(name = "mail.test-recipient")
    Optional<String> testRecipient;

    @ConfigProperty(name = "mail.site-url")
    String siteUrl;

    public boolean isEnabled() {
        return enabled;
    }

    public void sendTemplate(String recipientUid, String email, String name, Optional<Long> templateId, Map<String, Object> params) {
        if (!enabled) {
            LOG.debugf("Mail disabled, skipping template %s for user %s", templateId.orElse(null), recipientUid);
            return;
        }
        if (email == null || email.isBlank()) {
            LOG.infof("No email address for user %s, skipping template %s", recipientUid, templateId.orElse(null));
            return;
        }
        if (templateId.isEmpty() || apiKey.isEmpty() || senderEmail.isEmpty()) {
            LOG.warnf("Mail configuration incomplete (template, API key or sender), skipping mail for user %s", recipientUid);
            return;
        }

        try {
            Map<String, Object> recipient = new HashMap<>();
            recipient.put("email", testRecipient.orElse(email));
            if (name != null && !name.isBlank()) {
                recipient.put("name", name);
            }

            Map<String, Object> templateParams = new HashMap<>(params);
            templateParams.put("SITE_URL", siteUrl);

            Map<String, Object> body = new HashMap<>();
            body.put("sender", Map.of("email", senderEmail.get(), "name", senderName));
            body.put("to", List.of(recipient));
            body.put("templateId", templateId.get());
            body.put("params", templateParams);
            if (sandbox) {
                body.put("headers", Map.of("X-Sib-Sandbox", "drop"));
            }

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("api-key", apiKey.get())
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() >= 300) {
                LOG.errorf("Failed to send template %d to user %s (Status: %d, code: %s)",
                        templateId.get(), recipientUid, httpResponse.statusCode(), errorCode(httpResponse.body()));
                return;
            }

            LOG.infof("Sent template %d to user %s%s", templateId.get(), recipientUid,
                    testRecipient.isPresent() ? " (redirected to test recipient)" : "");
        } catch (Exception e) {
            LOG.errorf("Failed to send template %d to user %s: %s", templateId.get(), recipientUid, e.getClass().getSimpleName());
        }
    }

    private String errorCode(String responseBody) {
        try {
            return objectMapper.readTree(responseBody).path("code").asText("unknown");
        } catch (Exception e) {
            return "unknown";
        }
    }
}
