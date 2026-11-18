package fr.compass.core.forum.dto;

public record ForumModerationStatsResponse(
        double averageDecisionTimeSeconds,
        double averageAdminDecisionTimeSeconds,
        long aiValidatedCount,
        long incertainValidatedCount,
        long incertainTotalCount
) {}