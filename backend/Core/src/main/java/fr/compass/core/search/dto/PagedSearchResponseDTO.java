package fr.compass.core.search.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.List;

@Schema(name = "PagedSearchResponse", description = "Global wrapper containing the list of items and pagination metadata")
public record PagedSearchResponseDTO(
        @Schema(description = "The list of search results for the current page")
        List<SearchResponseDTO> items,

        @Schema(description = "Indicates if there is a next page available")
        Boolean hasNext
) {}