package fr.compass.graph.resource;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.service.CompanyService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.Collection;

@Path("/companies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CompanyResource {

    @Inject
    CompanyService companyService;

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response create(@HeaderParam("Authorization") String authHeader, CompanyRequest request) {
        return Response.status(201).entity(companyService.create(authHeader, request)).build();
    }

    @GET
    public Collection<CompanyResponse> findAll() {
        return companyService.findAll();
    }

    @GET
    @Path("/{id}")
    public CompanyResponse findById(@PathParam("id") String id) {
        return companyService.findById(id);
    }

    @PATCH
    @Path("/{id}/stats")
    @SecurityRequirement(name = "BearerAuth")
    public CompanyResponse updateStats(@PathParam("id") String id, @HeaderParam("Authorization") String authHeader, CompanyRequest request) {
        return companyService.updateStats(id, authHeader, request);
    }
}