package fr.compass.moderation.dto;

import jakarta.validation.constraints.NotBlank;

public record ForumModerationRequest(
        @NotBlank String schoolOrCompany,
        @NotBlank String message
) {}