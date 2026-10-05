package fr.compass.core.forum.dto;

import jakarta.validation.constraints.NotBlank;

public record ForumMessageStatusRequest(
        @NotBlank String status,
        String reason
) {}