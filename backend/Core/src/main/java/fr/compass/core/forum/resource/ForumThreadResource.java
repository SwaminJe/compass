package fr.compass.core.forum.resource;

import fr.compass.core.forum.dto.ForumThreadRequest;
import fr.compass.core.forum.dto.ForumThreadResponse;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.service.ForumThreadService;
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
public class ForumThreadResource {

    @Inject
    ForumThreadService forumThreadService;

    @GET
    @Path("/school/{schoolId}/threads")
    public List<ForumThreadSummary> getThreadsBySchool(@PathParam("schoolId") UUID schoolId) {
        return forumThreadService.getThreadsBySchool(schoolId);
    }

    @GET
    @Path("/company/{companyId}/threads")
    public List<ForumThreadSummary> getThreadsByCompany(@PathParam("companyId") UUID companyId) {
        return forumThreadService.getThreadsByCompany(companyId);
    }

    @POST
    @Path("/threads")
    @SecurityRequirement(name = "BearerAuth")
    public Response createThread(@HeaderParam("Authorization") String authHeader, ForumThreadRequest dto) {
        ForumThreadResponse thread = forumThreadService.createThread(authHeader, dto);
        return Response.status(Response.Status.CREATED).entity(thread).build();
    }

    @PATCH
    @Path("/threads/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateThread(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, ForumThreadRequest dto) {
        ForumThreadResponse thread = forumThreadService.updateThread(id, authHeader, dto);
        return Response.ok(thread).build();
    }

    @DELETE
    @Path("/threads/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteThread(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader) {
        forumThreadService.deleteThread(id, authHeader);
        return Response.noContent().build();
    }
}
