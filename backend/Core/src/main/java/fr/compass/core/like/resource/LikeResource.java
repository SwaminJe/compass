package fr.compass.core.like.resource;

import fr.compass.core.config.AuthService;
import fr.compass.core.like.dto.CreateLikeDto;
import fr.compass.core.like.dto.LikeResponseDto;
import fr.compass.core.like.service.LikeService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.List;
import java.util.UUID;

@Path("/likes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LikeResource {

    @Inject
    LikeService likeService;

    @Inject
    AuthService authService;

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response createLike(@HeaderParam("Authorization") String authHeader, CreateLikeDto dto) {
        String userId = authService.verifyUser(authHeader);
        LikeResponseDto responseDto = likeService.createLike(userId, dto);
        return Response.status(Response.Status.CREATED).entity(responseDto).build();
    }

    @GET
    @SecurityRequirement(name = "BearerAuth")
    public Response getMyLikes(@HeaderParam("Authorization") String authHeader) {
        String userId = authService.verifyUser(authHeader);
        List<LikeResponseDto> likes = likeService.getLikesByUser(userId);
        return Response.ok(likes).build();
    }

    @DELETE
    @Path("/school/{schoolId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteSchoolLike(@HeaderParam("Authorization") String authHeader, @PathParam("schoolId") UUID schoolId) {
        String userId = authService.verifyUser(authHeader);
        likeService.deleteSchoolLike(userId, schoolId);
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @DELETE
    @Path("/company/{companyId}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteCompanyLike(@HeaderParam("Authorization") String authHeader, @PathParam("companyId") UUID companyId) {
        String userId = authService.verifyUser(authHeader);
        likeService.deleteCompanyLike(userId, companyId);
        return Response.status(Response.Status.NO_CONTENT).build();
    }
}