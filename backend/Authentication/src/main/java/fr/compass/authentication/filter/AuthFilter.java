package fr.compass.authentication.filter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AuthFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext ctx) {
        String method = ctx.getMethod();
        String path = ctx.getUriInfo().getPath();

        boolean isProtected = (method.equals("PUT") || method.equals("DELETE"))
                && path.matches("/users/[^/]+");

        if (!isProtected) return;

        String authHeader = ctx.getHeaderString("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            ctx.abortWith(Response.status(401).entity("{\"error\":\"Missing token\"}").build());
            return;
        }

        String token = authHeader.substring(7);
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
            String tokenUid = decoded.getUid();
            String pathUid = path.split("/")[2];

            if (!tokenUid.equals(pathUid)) {
                ctx.abortWith(Response.status(403).entity("{\"error\":\"Forbidden\"}").build());
                return;
            }

            ctx.setProperty("uid", tokenUid);

        } catch (Exception e) {
            ctx.abortWith(Response.status(401).entity("{\"error\":\"Invalid token\"}").build());
        }
    }
}