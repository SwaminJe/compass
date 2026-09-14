package fr.compass.authentication.service;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class AuthService {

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

    public String verifyAdmin(String authHeader) {
        String uid = verifyToken(authHeader);

        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentSnapshot document = db.collection("users").document(uid).get().get();

            if (!document.exists()) {
                throw new WebApplicationException("User not found", 403);
            }

            String role = document.getString("role");
            if (!"admin".equals(role)) {
                throw new WebApplicationException("Access denied: Admin role required", 403);
            }

            return uid;
        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException("Error verifying admin rights", 500);
        }
    }

    public String verifyUser(String authHeader) {
        String uid = verifyToken(authHeader);

        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentSnapshot document = db.collection("users").document(uid).get().get();

            if (!document.exists()) {
                throw new WebApplicationException("User not found", 403);
            }

            String role = document.getString("role");
            if (!"user".equals(role) && !"admin".equals(role)) {
                throw new WebApplicationException("Access denied: Registered user role required", 403);
            }

            return uid;
        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException("Error verifying user rights", 500);
        }
    }
}