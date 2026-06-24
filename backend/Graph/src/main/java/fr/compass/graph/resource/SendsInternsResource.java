package fr.compass.graph.resource;

import fr.compass.graph.dto.SendsInternsRequest;
import fr.compass.graph.dto.SendsInternsResponse;
import fr.compass.graph.service.SendsInternsService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.Collection;

@Path("/sends-interns")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SendsInternsResource {

    @Inject
    SendsInternsService sendsInternsService;

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response create(@HeaderParam("Authorization") String authHeader, @Valid SendsInternsRequest request) {
        return Response.status(201).entity(sendsInternsService.create(authHeader, request)).build();
    }

    @GET
    @Path("/company/{companyId}")
    public Collection<SendsInternsResponse> findByCompany(@PathParam("companyId") String companyId) {
        return sendsInternsService.findByCompany(companyId);
    }

    @GET
    @Path("/school/{schoolId}")
    public Collection<SendsInternsResponse> findBySchool(@PathParam("schoolId") String schoolId) {
        return sendsInternsService.findBySchool(schoolId);
    }
}