package fr.compass.graph.resource;

import fr.compass.graph.dto.SearchResponse;
import fr.compass.graph.entity.SearchType;
import fr.compass.graph.service.SearchService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SearchResource {

    @Inject
    SearchService searchService;

    @GET
    public List<SearchResponse> search(
            @QueryParam("name") String name,
            @QueryParam("type") SearchType type
    ) {
        return searchService.search(name, type != null ? type : SearchType.ALL);
    }
}