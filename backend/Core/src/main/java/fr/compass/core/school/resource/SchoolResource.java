package fr.compass.core.school.resource;

import fr.compass.core.school.dto.SchoolCardResponse;
import fr.compass.core.school.dto.SchoolDetailReponse;
import fr.compass.core.school.dto.SchoolRequestDto;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.school.service.SchoolService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.util.UUID;

@Path("/schools")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SchoolResource {
    @Inject
    SchoolService schoolService;

    @GET
    @Path("/{id}/card")
    public SchoolCardResponse getCard(@PathParam("id") UUID id) {
        return schoolService.getCard(id);
    }

    @GET
    @Path("/{id}")
    public SchoolDetailReponse getDetail(@PathParam("id") UUID id) {
        return schoolService.getDetail(id);
    }

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response createSchool(@HeaderParam("Authorization") String authHeader, SchoolRequestDto dto) {
        SchoolEntity school = schoolService.createSchool(authHeader, dto);
        return Response.status(Response.Status.CREATED).entity(school).build();
    }

    @PATCH
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateSchool(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, SchoolRequestDto dto) {
        SchoolEntity school = schoolService.updateSchool(id, authHeader, dto);
        return Response.ok(school).build();
    }

    @DELETE
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteSchool(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader) {
        schoolService.deleteSchool(id, authHeader);
        return Response.status(Response.Status.NO_CONTENT).build();
    }
}