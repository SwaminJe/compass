package fr.compass.core.config;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AuthFilter implements ContainerRequestFilter {
    private static final String[] PUBLIC_GET = {
            "/schools", "/companies", "/forum", "/profile", "/reviews"
    };

    private static final String[] PUBLIC_POST = {
            "/search"
    };

    @Override
    public void filter(ContainerRequestContext ctx) {
        String method = ctx.getMethod();
        String path = ctx.getUriInfo().getPath();
        if (isPublic(method, path)) return;
        String authHeader = ctx.getHeaderString("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            ctx.abortWith(Response.status(401).entity("{\"error\":\"Missing token\"}").build());
            return;
        }
        String token = authHeader.substring(7);
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
            ctx.setProperty("uid", decoded.getUid());
            ctx.getHeaders().putSingle("X-User-Uid", decoded.getUid());
        } catch (Exception e) {
            ctx.abortWith(Response.status(401).entity("{\"error\":\"Invalid token\"}").build());
        }
    }

    private boolean isPublic(String method, String path) {
        for (String prefix : PUBLIC_GET) {
            if (path.startsWith(prefix)) return true;
        }
        for (String prefix : PUBLIC_POST) {
            if (path.startsWith(prefix)) return true;
        }
        return false;
    }
}
