package fr.compass.core.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FirebaseTestUtil {

    private static final String API_KEY = "AIzaSyDdP0WEG9-cbgkh3ZOjrAElZkQ9mYs9Vq4";

    // User principal de test — tr10oRInMrWTIGIl4dtHG7yQZgp1
    private static final String EMAIL = "moi@moi.fr";
    private static final String PASSWORD = "Moi1234!";
    public static final String TEST_UID = "tr10oRInMrWTIGIl4dtHG7yQZgp1";

    // Autre user de test pour simuler un visiteur authentifié
    private static final String OTHER_EMAIL = "test2@compass.fr";
    private static final String OTHER_PASSWORD = "654321";
    public static final String OTHER_UID = "eKWNRPjvTeOhciLp6sAQs49Yysh1";

    private static String cachedToken = null;
    private static String cachedOtherToken = null;

    public static String getBearerToken() {
        if (cachedToken != null) return cachedToken;
        cachedToken = "Bearer " + fetchToken(EMAIL, PASSWORD);
        return cachedToken;
    }

    public static String getOtherBearerToken() {
        if (cachedOtherToken != null) return cachedOtherToken;
        cachedOtherToken = "Bearer " + fetchToken(OTHER_EMAIL, OTHER_PASSWORD);
        return cachedOtherToken;
    }

    private static String fetchToken(String email, String password) {
        try {
            String body = """
                    {"email":"%s","password":"%s","returnSecureToken":true}
                    """.formatted(email, password);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode json = new ObjectMapper().readTree(response.body());
            return json.get("idToken").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get Firebase token for " + email, e);
        }
    }
}