package fr.compass.core.review.dto;

import java.util.UUID;

public record CreateReviewReponse (
    UUID id,
    String status,
    String reason
) {}
