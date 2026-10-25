package fr.compass.core.review.resource;

import fr.compass.core.config.AuthService;
import fr.compass.core.review.dto.*;
import fr.compass.core.review.service.ReviewService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.UUID;

@Path("/reviews")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReviewResource {

    @Inject
    ReviewService reviewService;

    @Inject
    AuthService authService;

    @GET
    @Path("/school/{schoolId}")
    public Response getBySchool(
            @PathParam("schoolId") UUID schoolId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        return Response.ok(reviewService.getBySchool(schoolId, page, size)).build();
    }

    @GET
    @Path("/company/{companyId}")
    public Response getByCompany(
            @PathParam("companyId") UUID companyId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        return Response.ok(reviewService.getByCompany(companyId, page, size)).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") UUID id) {
        return Response.ok(reviewService.getById(id)).build();
    }

    @POST
    @Path("/school")
    @SecurityRequirement(name = "BearerAuth")
    public Response createSchoolReview(
            @HeaderParam("Authorization") String authHeader,
            @Valid CreateSchoolReviewRequest request) {
        String uid = authService.verifyUser(authHeader);
        CreateReviewReponse response = reviewService.createSchoolReview(request, uid, authHeader);
        int statusCode = response.id() != null ? 201 : 200;
        return Response.status(statusCode).entity(response).build();
    }

    @POST
    @Path("/internship")
    @SecurityRequirement(name = "BearerAuth")
    public Response createInternshipReview(
            @HeaderParam("Authorization") String authHeader,
            @Valid CreateInternshipReviewRequest request) {
        String uid = authService.verifyUser(authHeader);
        CreateReviewReponse response = reviewService.createInternshipReview(request, uid, authHeader);
        int statusCode = response.id() != null ? 201 : 200;
        return Response.status(statusCode).entity(response).build();
    }

    @POST
    @Path("/{id}/report")
    @SecurityRequirement(name = "BearerAuth")
    public Response reportReview(
            @HeaderParam("Authorization") String authHeader,
            @PathParam("id") UUID id,
            @Valid ReportRequest request) {
        String uid = authService.verifyUser(authHeader);
        reviewService.reportReview(id, request, uid, authHeader);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateStatus(
            @HeaderParam("Authorization") String authHeader,
            @PathParam("id") UUID id,
            @Valid ReviewStatusRequest request) {
        authService.verifyAdmin(authHeader);
        reviewService.updateStatus(id, request.status(), request.reason(), authHeader);
        return Response.noContent().build();
    }

    @GET
    @Path("/pending")
    @SecurityRequirement(name = "BearerAuth")
    public Response getPendingReviews(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        authService.verifyAdmin(authHeader);
        return Response.ok(reviewService.getPendingReviews(page, size)).build();
    }

    @GET
    @Path("/rejected")
    @SecurityRequirement(name = "BearerAuth")
    public Response getRejectedReviews(
            @HeaderParam("Authorization") String authHeader,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        authService.verifyAdmin(authHeader);
        return Response.ok(reviewService.getRejectedReviews(page, size)).build();
    }

    @GET
    @Path("/stats")
    @SecurityRequirement(name = "BearerAuth")
    public Response getModerationStats(@HeaderParam("Authorization") String authHeader) {
        authService.verifyAdmin(authHeader);
        return Response.ok(reviewService.getModerationStats()).build();
    }
}