package fr.compass.core.review.resource;

import fr.compass.core.config.AuthService;
import fr.compass.core.review.dto.CreateInternshipReviewRequest;
import fr.compass.core.review.dto.CreateSchoolReviewRequest;
import fr.compass.core.review.dto.ReviewStatusRequest;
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
        String uid = authService.verifyToken(authHeader);
        UUID id = reviewService.createSchoolReview(request, uid);
        return Response.status(201).entity(id).build();
    }

    @POST
    @Path("/internship")
    @SecurityRequirement(name = "BearerAuth")
    public Response createInternshipReview(
            @HeaderParam("Authorization") String authHeader,
            @Valid CreateInternshipReviewRequest request) {
        String uid = authService.verifyToken(authHeader);
        UUID id = reviewService.createInternshipReview(request, uid);
        return Response.status(201).entity(id).build();
    }

    @PATCH
    @Path("/{id}/status")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateStatus(
            @HeaderParam("Authorization") String authHeader,
            @PathParam("id") UUID id,
            @Valid ReviewStatusRequest request) {
        authService.verifyToken(authHeader);
        reviewService.updateStatus(id, request.status());
        return Response.noContent().build();
    }
}