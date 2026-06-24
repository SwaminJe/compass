package fr.compass.core.review.dto;

import java.util.List;

public record PagedReviewResponse(
        List<ReviewCardResponse> items,
        boolean hasNext
) {}