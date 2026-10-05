package fr.compass.core.review.dto;

import java.util.List;

public record PagedModeratedReviewResponse(
        List<PendingReviewResponse> items,
        boolean hasNext
) {}