package fr.compass.core.forum.resource;

import fr.compass.core.forum.dto.ForumMessageRequest;
import fr.compass.core.forum.dto.ForumMessageResponse;
import fr.compass.core.forum.service.ForumMessageService;
import jakarta.inject.Inject;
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
}
