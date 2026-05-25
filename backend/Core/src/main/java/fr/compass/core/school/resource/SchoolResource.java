package fr.compass.core.school.resource;

import fr.compass.core.school.dto.SchoolCardResponse;
import fr.compass.core.school.dto.SchoolDetailReponse;
import fr.compass.core.school.service.SchoolService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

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
}
