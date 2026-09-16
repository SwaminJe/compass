package fr.compass.graph.resource;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.service.SchoolService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.Collection;

@Path("/schools")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SchoolResource {

    @Inject
    SchoolService schoolService;

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response create(@HeaderParam("Authorization") String authHeader, SchoolRequest request) {
        return Response.status(201).entity(schoolService.create(authHeader, request)).build();
    }

    @GET
    public Collection<SchoolResponse> findAll() {
        return schoolService.findAll();
    }

    @GET
    @Path("/{id}")
    public SchoolResponse findById(@PathParam("id") String id) {
        return schoolService.findById(id);
    }

    @PATCH
    @Path("/{id}/stats")
    @SecurityRequirement(name = "BearerAuth")
    public SchoolResponse updateStats(@PathParam("id") String id, @HeaderParam("Authorization") String authHeader, SchoolRequest request) {
        return schoolService.updateStats(id, authHeader, request);
    }

    @PATCH
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public SchoolResponse update(@PathParam("id") String id, @HeaderParam("Authorization") String authHeader, SchoolRequest request) {
        return schoolService.update(id, authHeader, request);
    }

    @DELETE
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response delete(@PathParam("id") String id, @HeaderParam("Authorization") String authHeader) {
        schoolService.delete(id, authHeader);
        return Response.noContent().build();
    }
}