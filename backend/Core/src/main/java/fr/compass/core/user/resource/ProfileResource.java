package fr.compass.core.user.resource;

import fr.compass.core.user.dto.ProfileResponse;
import fr.compass.core.user.service.AuthService;
import fr.compass.core.user.service.ProfileService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import java.util.UUID;

@Path("/profile")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfileResource {
    @Inject
    ProfileService profileService;

    @Inject
    AuthService authService;

    @GET
    @Path("/{uid}")
    @SecurityRequirement(name = "BearerAuth")
    public ProfileResponse getProfile(
            @PathParam("uid") String uid,
            @HeaderParam("Authorization") String authHeader) {
        String callerUid = null;
        if (authHeader != null) {
            try {
                callerUid = authService.verifyToken(authHeader);
            } catch (Exception e) {

            }
        }
        boolean isOwner = uid.equals(callerUid);
        System.out.println(authHeader);
        System.out.println(uid);
        System.out.println(callerUid);
        return profileService.getProfile(uid, isOwner);
    }

    @PATCH
    @Path("/{uid}/reviews/{reviewId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response toggleReviewAnonymous(
            @PathParam("uid") String uid,
            @PathParam("reviewId") UUID reviewId,
            @HeaderParam("Authorization") String authHeader) {
        String callerUid = authService.verifyToken(authHeader);
        if (!uid.equals(callerUid)) {
            return Response.status(403).entity("{\"error\":\"Forbidden\"}").build();
        }
        profileService.toggleReviewAnonymous(uid, reviewId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{uid}/reviews/{reviewId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteReview(
            @PathParam("uid") String uid,
            @PathParam("reviewId") UUID reviewId,
            @HeaderParam("Authorization") String authHeader) {
        String callerUid = authService.verifyToken(authHeader);
        if (!uid.equals(callerUid)) {
            return Response.status(403).entity("{\"error\":\"Forbidden\"}").build();
        }
        profileService.deleteReview(uid, reviewId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{uid}/messages/{messageId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response toggleMessageAnonymous(
            @PathParam("uid") String uid,
            @PathParam("messageId") UUID messageId,
            @HeaderParam("X-User-Uid") String callerUid) {
        if (!uid.equals(callerUid)) {
            return Response.status(403).entity("{\"error\":\"Forbidden\"}").build();
        }
        profileService.toggleMessageAnonymous(uid, messageId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{uid}/messages/{messageId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteMessage(
            @PathParam("uid") String uid,
            @PathParam("messageId") UUID messageId,
            @HeaderParam("X-User-Uid") String callerUid) {
        if (!uid.equals(callerUid)) {
            return Response.status(403).entity("{\"error\":\"Forbidden\"}").build();
        }
        profileService.deleteMessage(uid, messageId);
        return Response.noContent().build();
    }
}
