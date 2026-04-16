package fr.compass.graph.resource;

import fr.compass.graph.dto.ReviewRequest;
import fr.compass.graph.dto.ReviewResponse;
import fr.compass.graph.service.ReviewService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.Collection;

@Path("/reviews")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReviewResource {

    @Inject
    ReviewService reviewService;

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response create(@HeaderParam("Authorization") String authHeader, @Valid ReviewRequest request) {
        reviewService.create(authHeader, request);
        return Response.status(201).build();
    }

    @GET
    @Path("/company/{companyId}")
    public Collection<ReviewResponse> findByCompany(@PathParam("companyId") Long companyId) {
        return reviewService.findByCompany(companyId);
    }

    @GET
    @Path("/school/{schoolId}")
    public Collection<ReviewResponse> findBySchool(@PathParam("schoolId") Long schoolId) {
        return reviewService.findBySchool(schoolId);
    }

    @GET
    @Path("/company/{companyId}/rating")
    public Response getAverageRating(@PathParam("companyId") Long companyId) {
        return Response.ok(reviewService.getAverageRating(companyId)).build();
    }
}