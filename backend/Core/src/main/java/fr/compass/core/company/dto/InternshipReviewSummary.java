package fr.compass.core.company.dto;

import fr.compass.core.review.entity.InternshipReview;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class InternshipReviewSummary {
    private UUID id;
    private String userId;
    private String displayName;
    private String position;
    private InternshipReview.InternshipType type;
    private Float ratingGlobal;
    private String content;
}
