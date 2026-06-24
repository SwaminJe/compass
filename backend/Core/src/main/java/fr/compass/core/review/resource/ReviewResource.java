package fr.compass.core.review.resource;

import fr.compass.core.review.service.ReviewService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

@Path("/reviews")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReviewResource {

    @Inject
    ReviewService reviewService;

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
}