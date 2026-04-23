package fr.compass.authentication.service;

import com.google.firebase.auth.FirebaseAuth;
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
}