package fr.compass.core.company.resource;

import fr.compass.core.company.dto.CompanyCardResponse;
import fr.compass.core.company.dto.CompanyDetailResponse;
import fr.compass.core.company.dto.CompanyRequestDto;
import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.company.service.CompanyService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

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

    @POST
    @SecurityRequirement(name = "BearerAuth")
    public Response createCompany(@HeaderParam("Authorization") String authHeader, CompanyRequestDto dto) {
        CompanyEntity company = companyService.createCompany(authHeader, dto);
        return Response.status(Response.Status.CREATED).entity(company).build();
    }

    @PATCH
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response updateCompany(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader, CompanyRequestDto dto) {
        CompanyEntity company = companyService.updateCompany(id, authHeader, dto);
        return Response.ok(company).build();
    }

    @DELETE
    @Path("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    public Response deleteCompany(@PathParam("id") UUID id, @HeaderParam("Authorization") String authHeader) {
        companyService.deleteCompany(id, authHeader);
        return Response.status(Response.Status.NO_CONTENT).build();
    }
}