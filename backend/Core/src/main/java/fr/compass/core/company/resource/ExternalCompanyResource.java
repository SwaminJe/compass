package fr.compass.core.company.resource;

import fr.compass.core.company.dto.ExternalCompany;
import fr.compass.core.company.service.ExternalCompanyService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/companies/external-search")
@Produces(MediaType.APPLICATION_JSON)
public class ExternalCompanyResource {
    @Inject
    ExternalCompanyService externalCompanyService;

    @GET
    public Response search(@QueryParam("q") String query) {
        if (query == null || query.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Le paramètre q est requis\"}")
                    .build();
        }
        List<ExternalCompany> results = externalCompanyService.search(query);
        return Response.ok(results).build();
    }
}
