package fr.compass.moderation.dto;

import jakarta.validation.constraints.NotBlank;

public record ModerationRequest (
    @NotBlank String schoolOrCompany,
    @NotBlank String review
) {}
