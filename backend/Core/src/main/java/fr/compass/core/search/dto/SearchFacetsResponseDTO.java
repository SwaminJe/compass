package fr.compass.core.search.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.List;

@Schema(name = "SearchFacetsResponse", description = "Distinct filter values available for the search")
public record SearchFacetsResponseDTO(
        @Schema(description = "Distinct cities, sorted alphabetically")
        List<String> cities,

        @Schema(description = "Distinct tags (school domains and company sectors), sorted alphabetically")
        List<String> tags
) {}
