package fr.compass.core.search.dto;

import java.util.List;

public record SearchRequestDTO(
        String name,
        List<String> cities,
        List<String> tags,
        String type,
        List<RatingFilterDTO> ratings
) {}