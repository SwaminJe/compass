package fr.compass.core.review.dto;

public record ReviewModerationStatsResponse(
        double averageDecisionTimeSeconds,
        long aiValidatedCount,
        long incertainValidatedCount,
        long incertainTotalCount
) {}