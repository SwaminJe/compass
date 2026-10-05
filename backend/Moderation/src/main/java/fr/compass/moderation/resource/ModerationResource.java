package fr.compass.moderation.resource;

import fr.compass.moderation.dto.ForumModerationRequest;
import fr.compass.moderation.dto.ModerationRequest;
import fr.compass.moderation.service.ModerationService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/moderation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ModerationResource {
    @Inject
    ModerationService moderationService;

    @POST
    @Path("/review")
    public Response moderateReview(@Valid ModerationRequest request) {
        return Response.ok(moderationService.moderate(request.schoolOrCompany(), request.review())).build();
    }

    @POST
    @Path("/forum")
    public Response moderateForumMessage(@Valid ForumModerationRequest request) {
        return Response.ok(moderationService.moderateForumMessage(request.schoolOrCompany(), request.message())).build();
    }
}