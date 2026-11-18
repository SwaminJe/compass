package fr.compass.authentication.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import com.google.firebase.cloud.FirestoreClient;
import fr.compass.authentication.dto.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class UserRepository {

    private static final String COLLECTION = "users";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @ConfigProperty(name = "firebase.api-key")
    String apiKey;

    public LoginResponse login(LoginRequest request) {
        try {
            String body = String.format(
                    "{\"email\":\"%s\",\"password\":\"%s\",\"returnSecureToken\":true}",
                    request.getEmail(), request.getPassword()
            );

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = this.httpClient
                    .send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new WebApplicationException("Invalid email or password", 401);
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response.body());
            String idToken = json.get("idToken").asText();
            String localId = json.get("localId").asText();
            String newRefreshToken = json.get("refreshToken").asText();

            UserResponse user = findByUid(localId);

            return LoginResponse.builder()
                    .token(idToken)
                    .refreshToken(newRefreshToken)
                    .uid(localId)
                    .email(user.getEmail())
                    .displayName(user.getDisplayName())
                    .role(user.getRole())
                    .build();

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    public UserResponse create(RegisterRequest request) {
        try {
            UserRecord.CreateRequest createRequest = new UserRecord.CreateRequest()
                    .setEmail(request.getEmail())
                    .setPassword(request.getPassword())
                    .setDisplayName(request.getDisplayName());

            UserRecord userRecord = FirebaseAuth.getInstance().createUser(createRequest);

            Firestore db = FirestoreClient.getFirestore();
            Map<String, Object> userData = new HashMap<>();
            userData.put("uid", userRecord.getUid());
            userData.put("email", userRecord.getEmail());
            userData.put("displayName", userRecord.getDisplayName());
            userData.put("role", "user");
            userData.put("profilePicture", null);
            putEmptyProfileFields(userData);
            db.collection(COLLECTION).document(userRecord.getUid()).set(userData).get();

            return UserResponse.builder()
                    .uid(userRecord.getUid())
                    .email(userRecord.getEmail())
                    .displayName(userRecord.getDisplayName())
                    .role("user")
                    .build();

        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    public LoginResponse createAnonymous() {
        try {
            String body = "{\"returnSecureToken\":true}";

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = this.httpClient
                    .send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new WebApplicationException("Failed to create anonymous user", 500);
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response.body());
            String idToken = json.get("idToken").asText();
            String refreshToken = json.get("refreshToken").asText();
            String localId = json.get("localId").asText();

            Firestore db = FirestoreClient.getFirestore();
            Map<String, Object> userData = new HashMap<>();
            userData.put("uid", localId);
            userData.put("role", "anonymous");
            userData.put("profilePicture", null);
            putEmptyProfileFields(userData);
            db.collection("users").document(localId).set(userData).get();

            return LoginResponse.builder()
                    .token(idToken)
                    .refreshToken(refreshToken)
                    .uid(localId)
                    .email(null)
                    .displayName(null)
                    .role("anonymous")
                    .build();

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    public LoginResponse refresh(String refreshToken) {
        try {
            String body = "grant_type=refresh_token&refresh_token=" + refreshToken;

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://securetoken.googleapis.com/v1/token?key=" + apiKey))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = this.httpClient
                    .send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new WebApplicationException("Invalid refresh token", 401);
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response.body());
            String newIdToken = json.get("id_token").asText();
            String newRefreshToken = json.get("refresh_token").asText();
            String localId = json.get("user_id").asText();

            UserResponse user = findByUid(localId);

            return LoginResponse.builder()
                    .token(newIdToken)
                    .refreshToken(newRefreshToken)
                    .uid(localId)
                    .email(user.getEmail())
                    .displayName(user.getDisplayName())
                    .role(user.getRole())
                    .build();

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    // Firebase emails the reset link itself. An unknown address is not reported
    // back, so the endpoint cannot be used to find out which emails have an account.
    public void sendPasswordResetEmail(String email) {
        try {
            String body = new ObjectMapper().writeValueAsString(
                    Map.of("requestType", "PASSWORD_RESET", "email", email)
            );

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = this.httpClient
                    .send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.body().contains("EMAIL_NOT_FOUND")) {
                return;
            }
            if (response.body().contains("TOO_MANY_ATTEMPTS_TRY_LATER")) {
                throw new WebApplicationException("Too many attempts, try again later", 429);
            }
            if (response.body().contains("INVALID_EMAIL")) {
                throw new WebApplicationException("Invalid email", 400);
            }
            throw new WebApplicationException("Password reset failed", 502);

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    public LoginResponse convertAnonymous(String authHeader, RegisterRequest request) {
        try {
            String token = authHeader.substring(7);
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
            String uid = decoded.getUid();

            UserRecord.UpdateRequest updateRequest = new UserRecord.UpdateRequest(uid)
                    .setEmail(request.getEmail())
                    .setPassword(request.getPassword());
            if (request.getDisplayName() != null) updateRequest.setDisplayName(request.getDisplayName());
            FirebaseAuth.getInstance().updateUser(updateRequest);

            Firestore db = FirestoreClient.getFirestore();
            Map<String, Object> updates = new HashMap<>();
            updates.put("email", request.getEmail());
            updates.put("displayName", request.getDisplayName());
            updates.put("role", "user");
            db.collection("users").document(uid).update(updates).get();

            return login(new LoginRequest() {{
                setEmail(request.getEmail());
                setPassword(request.getPassword());
            }});

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    public UserResponse findByUid(String uid) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            var doc = db.collection(COLLECTION).document(uid).get().get();

            if (!doc.exists()) throw new WebApplicationException("User not found", 404);

            return UserResponse.builder()
                    .uid(uid)
                    .email(doc.getString("email"))
                    .displayName(doc.getString("displayName"))
                    .role(doc.getString("role"))
                    .profilePicture(doc.getString("profilePicture"))
                    .description(doc.getString("description"))
                    .birthDate(doc.getString("birthDate"))
                    .gender(doc.getString("gender"))
                    .currentJobPosition(doc.getString("currentJobPosition"))
                    .build();

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    public UserResponse update(String uid, UpdateRequest request) {
        try {
            UserRecord.UpdateRequest updateRequest = new UserRecord.UpdateRequest(uid);
            if (request.getEmail() != null) updateRequest.setEmail(request.getEmail());
            if (request.getDisplayName() != null) updateRequest.setDisplayName(request.getDisplayName());
            if (request.getPassword() != null) updateRequest.setPassword(request.getPassword());
            FirebaseAuth.getInstance().updateUser(updateRequest);

            Firestore db = FirestoreClient.getFirestore();
            Map<String, Object> updates = new HashMap<>();
            if (request.getEmail() != null) updates.put("email", request.getEmail());
            if (request.getDisplayName() != null) updates.put("displayName", request.getDisplayName());
            // The profile picture only lives in Firestore; an empty string removes it
            if (request.getProfilePicture() != null) {
                updates.put("profilePicture", request.getProfilePicture().isBlank() ? null : request.getProfilePicture());
            }
            // Profile fields only live in Firestore; an empty string clears the field
            if (request.getDescription() != null) updates.put("description", emptyToNull(request.getDescription()));
            if (request.getBirthDate() != null) updates.put("birthDate", emptyToNull(request.getBirthDate()));
            if (request.getGender() != null) updates.put("gender", emptyToNull(request.getGender()));
            if (request.getCurrentJobPosition() != null) updates.put("currentJobPosition", emptyToNull(request.getCurrentJobPosition()));
            if (!updates.isEmpty()) db.collection(COLLECTION).document(uid).update(updates).get();

            return findByUid(uid);

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    public void delete(String uid) {
        try {
            FirebaseAuth.getInstance().deleteUser(uid);
            FirestoreClient.getFirestore().collection(COLLECTION).document(uid).delete().get();
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    public List<UserResponse> findBanned() {
        try {
            Firestore db = FirestoreClient.getFirestore();
            return db.collection(COLLECTION).whereEqualTo("role", "banned").get().get().getDocuments().stream()
                    .map(doc -> UserResponse.builder()
                            .uid(doc.getId())
                            .email(doc.getString("email"))
                            .displayName(doc.getString("displayName"))
                            .role(doc.getString("role"))
                            .profilePicture(doc.getString("profilePicture"))
                            .build())
                    .toList();
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 500);
        }
    }

    public UserResponse ban(String uid) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            var doc = db.collection(COLLECTION).document(uid).get().get();
            if (!doc.exists()) throw new WebApplicationException("User not found", 404);

            Map<String, Object> updates = new HashMap<>();
            updates.put("role", "banned");
            db.collection(COLLECTION).document(uid).update(updates).get();

            return findByUid(uid);

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    public UserResponse unban(String uid) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            var doc = db.collection(COLLECTION).document(uid).get().get();
            if (!doc.exists()) throw new WebApplicationException("User not found", 404);

            Map<String, Object> updates = new HashMap<>();
            updates.put("role", "user");
            db.collection(COLLECTION).document(uid).update(updates).get();

            return findByUid(uid);

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    private void putEmptyProfileFields(Map<String, Object> userData) {
        userData.put("description", null);
        userData.put("birthDate", null);
        userData.put("gender", null);
        userData.put("currentJobPosition", null);
    }

    private String emptyToNull(String value) {
        return value.isBlank() ? null : value;
    }
}