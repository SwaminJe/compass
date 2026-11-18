package fr.compass.authentication.service;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@ApplicationScoped
public class AuthService {

    public static final String BANNED_ROLE = "banned";

    public static WebApplicationException accountBanned() {
        return new WebApplicationException(Response.status(403)
                .entity(Map.of("code", "ACCOUNT_BANNED", "message", "Account banned"))
                .type(MediaType.APPLICATION_JSON)
                .build());
    }

    public String verifyToken(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new WebApplicationException("Missing token", 401);
            }
            String token = authHeader.substring(7);
            return FirebaseAuth.getInstance().verifyIdToken(token).getUid();
        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException("Invalid token", 401);
        }
    }

    public String verifyNotBanned(String authHeader) {
        String uid = verifyToken(authHeader);
        if (BANNED_ROLE.equals(readRole(uid, "Error verifying user rights"))) {
            throw accountBanned();
        }
        return uid;
    }

    public String verifyAdmin(String authHeader) {
        String uid = verifyToken(authHeader);
        String role = readRole(uid, "Error verifying admin rights");
        if (BANNED_ROLE.equals(role)) {
            throw accountBanned();
        }
        if (!"admin".equals(role)) {
            throw new WebApplicationException("Access denied: Admin role required", 403);
        }
        return uid;
    }

    public String verifyUser(String authHeader) {
        String uid = verifyToken(authHeader);
        String role = readRole(uid, "Error verifying user rights");
        if (BANNED_ROLE.equals(role)) {
            throw accountBanned();
        }
        if (!"user".equals(role) && !"admin".equals(role)) {
            throw new WebApplicationException("Access denied: Registered user role required", 403);
        }
        return uid;
    }

    private String readRole(String uid, String errorMessage) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentSnapshot document = db.collection("users").document(uid).get().get();
            if (!document.exists()) {
                throw new WebApplicationException("User not found", 403);
            }
            return document.getString("role");
        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException(errorMessage, 500);
        }
    }
}
