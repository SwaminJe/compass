package fr.compass.core.school.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class SchoolReviewSummary {
    private UUID id;
    private String userId;
    private String displayName;
    private String program;
    private Float ratingGlobal;
    private String content;
}
