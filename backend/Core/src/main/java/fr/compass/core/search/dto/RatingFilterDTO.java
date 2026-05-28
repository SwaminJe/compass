package fr.compass.core.search.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
        name = "RatingFilter",
        description = "Advanced filter used to apply dynamic comparisons on rating metrics"
)
public record RatingFilterDTO(
        @Schema(
                description = "he specific rating field target for the comparison",
                enumeration = {
                        "ratingAvg", "ratingCoursesAvg", "ratingJobMarketAvg",
                        "ratingTeachingAvg", "ratingWorkloadAvg", "ratingFacultyAvg",
                        "ratingAtmosphereAvg", "ratingSupervisionAvg", "ratingTasksAvg"
                }
        )
        String field,

        @Schema(
                description = "The comparison operator type to apply",
                enumeration = {"exact", "sup", "inf", "range"}
        )
        String matchType,

        @Schema(
                description = "The target threshold value (used for exact, sup, inf, and acts as the minimum value for a range)"
        )
        Float value,

        @Schema(
                description = "The maximum threshold value (strictly used when matchType is set to 'range')"
        )
        Float max
) {}