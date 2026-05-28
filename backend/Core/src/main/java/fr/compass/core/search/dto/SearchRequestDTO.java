package fr.compass.core.search.dto;

import java.util.List;

public record SearchRequestDTO(
        String name,
        String city,
        String tag,
        String type,
        List<RatingFilterDTO> ratings
) {}