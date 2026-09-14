package fr.compass.core.review.dto;

import java.util.UUID;

public record PendingReviewResponse (
    UUID id,
    String title,
    String content,
    String authorName,
    long reportCount
) {}
