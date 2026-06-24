package fr.compass.core.review.dto;

import java.util.UUID;

public record ReviewCardResponse(
        UUID id,
        String title,
        Float ratingGlobal,
        String displayName,
        String type
) {}