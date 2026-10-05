package fr.compass.core.forum.dto;

import jakarta.validation.constraints.NotBlank;

public record ForumReportRequest(
        @NotBlank String reason
) {}