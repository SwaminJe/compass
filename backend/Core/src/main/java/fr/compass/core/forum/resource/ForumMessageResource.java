package fr.compass.core.forum.resource;

import fr.compass.core.config.AuthService;
import fr.compass.core.forum.dto.*;
import fr.compass.core.forum.service.ForumMessageService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.List;
import java.util.UUID;

@Path("/forum")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ForumMessageResource {

    @Inject
    ForumMessageService forumMessageService;

    @Inject
    AuthService authService;

    @GET
    @Path("/threads/{threadId}/messages")
    public List<ForumMessageResponse> getMessagesByThread(@PathParam("threadId") UUID threadId) {
        return forumMessageService.getMessagesByThread(threadId);
    }

    @POST
    @Path("/threads/{threadId}/messages")
    @SecurityRequirement(name = "BearerAuth")
    public Response createMessage(@PathParam("threadId") UUID threadId, @HeaderParam("Authorization") String authHeader, ForumMessageRequest dto) {
        ForumMessageResponse message = forumMessageService.createMessage(threadId, authHeader, dto);
        return Response.status(Response.Status.CREATED).entity(message).build();
    }

    @PATCH
    @Path("/messages/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateMessage(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, ForumMessageRequest dto) {
        ForumMessageResponse message = forumMessageService.updateMessage(id, authHeader, dto);
        return Response.ok(message).build();
    }

    @DELETE
    @Path("/messages/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteMessage(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader) {
        forumMessageService.deleteMessage(id, authHeader);
        return Response.noContent().build();
    }

    @POST
    @Path("/messages/{id}/report")
    @SecurityRequirement(name = "BearerAuth")
    public Response reportMessage(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, @Valid ForumReportRequest request) {
        String uid = authService.verifyUser(authHeader);
        forumMessageService.reportMessage(id, request, uid);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/messages/{id}/status")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateMessageStatus(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, @Valid ForumMessageStatusRequest request) {
        authService.verifyAdmin(authHeader);
        forumMessageService.updateMessageStatus(id, request.status(), request.reason());
        return Response.noContent().build();
    }

    @GET
    @Path("/messages/pending")
    @SecurityRequirement(name = "BearerAuth")
    public Response getPendingMessages(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        authService.verifyAdmin(authHeader);
        return Response.ok(forumMessageService.getPendingMessages(page, size)).build();
    }

    @GET
    @Path("/messages/rejected")
    @SecurityRequirement(name = "BearerAuth")
    public Response getRejectedMessages(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        authService.verifyAdmin(authHeader);
        return Response.ok(forumMessageService.getRejectedMessages(page, size)).build();
    }

    @GET
    @Path("/messages/stats")
    @SecurityRequirement(name = "BearerAuth")
    public Response getModerationStats(@HeaderParam("Authorization") String authHeader) {
        authService.verifyAdmin(authHeader);
        return Response.ok(forumMessageService.getModerationStats()).build();
    }
}