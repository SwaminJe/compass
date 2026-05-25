package fr.compass.core.company.resource;

import fr.compass.core.company.dto.CompanyCardResponse;
import fr.compass.core.company.dto.CompanyDetailResponse;
import fr.compass.core.company.service.CompanyService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.UUID;

@Path("/companies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CompanyResource {
    @Inject
    CompanyService companyService;

    @GET
    @Path("/{id}/card")
    public CompanyCardResponse getCard(@PathParam("id") UUID id) {
        return companyService.getCard(id);
    }

    @GET
    @Path("/{id}")
    public CompanyDetailResponse getDetail(@PathParam("id") UUID id) {
        return companyService.getDetail(id);
    }
}
