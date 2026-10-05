package fr.compass.core.review.dto;

import java.util.List;
import java.util.UUID;

public record PendingReviewResponse (
    UUID id,
    String title,
    String content,
    String authorName,
    long reportCount,
    String estabishementName,
    String type,
    String aiReason,
    List<String> reportReasons
) {}
