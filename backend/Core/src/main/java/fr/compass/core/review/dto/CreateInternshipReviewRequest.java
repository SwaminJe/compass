package fr.compass.core.review.dto;

import jakarta.validation.constraints.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

public record CreateInternshipReviewRequest(
        @NotNull
        @Schema(example = "uuid-de-l-entreprise")
        UUID companyId,

        @Schema(example = "uuid-de-l-ecole")
        UUID schoolId,

        @NotNull
        @Schema(example = "2024-04-01")
        LocalDate dateStart,

        @NotNull
        @Schema(example = "2024-09-30")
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

        @NotBlank
        @Schema(example = "Data Engineer")
        String position,

        @NotNull
        @Schema(example = "stage", enumeration = {"stage", "alternance"})
        String type,

        @NotNull @Positive
        @Schema(example = "24")
        Integer durationWeeks,

        @Schema(example = "8")
        Integer searchDurationWeeks,

        @NotNull @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.5")
        Float ratingAtmosphere,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.0")
        Float ratingSupervision,

        @DecimalMin("1") @DecimalMax("5")
        @Schema(example = "4.5")
        Float ratingTasks,

        @Schema(example = "between_800_and_1200", enumeration = {"none", "between_less_than_500", "between_500_and_800", "between_800_and_1200", "between_1200_and_1500", "more_than_1500"})
        String salaryRange,

        @Schema(example = "false")
        boolean anonymous
) {}