package fr.compass.core.review.dto;

import jakarta.validation.constraints.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

public record CreateSchoolReviewRequest(
        @NotNull
        @Schema(example = "uuid-de-l-ecole")
        UUID schoolId,

        @NotNull
        @Schema(example = "2021-09-01")
        LocalDate dateStart,

        @NotNull
        @Schema(example = "2024-06-30")
        LocalDate dateEnd,

        @NotBlank @Size(max = 255)
        @Schema(example = "title")
        String title,

        @NotBlank @Size(min = 100, max = 2000)
        @Schema(example = "description")
        String content,

        @NotNull @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.5")
        Float ratingGlobal,

        @NotNull @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.5")
        Float ratingCourses,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.0")
        Float ratingJobMarket,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.0")
        Float ratingTeaching,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "3.5")
        Float ratingWorkload,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.5")
        Float ratingFaculty,

        @Schema(example = "Informatique et Réseaux")
        String program,

        @Schema(example = "false")
        boolean anonymous
) {}