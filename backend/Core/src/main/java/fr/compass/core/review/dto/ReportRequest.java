package fr.compass.core.review.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportRequest (
        @NotBlank String reason
) {}
