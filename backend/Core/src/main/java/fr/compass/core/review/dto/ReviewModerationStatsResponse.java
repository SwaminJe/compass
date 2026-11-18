package fr.compass.core.review.dto;

public record ReviewModerationStatsResponse(
        double averageDecisionTimeSeconds,
        double averageAdminDecisionTimeSeconds,
        long aiValidatedCount,
        long incertainValidatedCount,
        long incertainTotalCount
) {}