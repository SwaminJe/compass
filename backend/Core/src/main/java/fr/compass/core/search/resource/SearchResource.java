package fr.compass.core.search.resource;

import fr.compass.core.search.dto.PagedSearchResponseDTO;
import fr.compass.core.search.dto.SearchFacetsResponseDTO;
import fr.compass.core.search.dto.SearchRequestDTO;
import fr.compass.core.search.dto.SearchResponseDTO;
import fr.compass.core.search.service.SearchService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * REST endpoint using POST to handle multi-rating filter payloads.
 */
@Path("/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SearchResource {

    @Inject
    SearchService searchService;

    @POST
    public Response search(
            SearchRequestDTO request,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {

        PagedSearchResponseDTO response = searchService.search(request, page, size);
        return Response.ok(response).build();
    }

    @GET
    @Path("/facets")
    public Response getFacets(@QueryParam("type") String type) {
        SearchFacetsResponseDTO response = searchService.getFacets(type);
        return Response.ok(response).build();
    }
}