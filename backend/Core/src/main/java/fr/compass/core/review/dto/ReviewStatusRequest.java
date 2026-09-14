package fr.compass.core.review.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewStatusRequest(
        @NotBlank String status,
        String reason
) {}