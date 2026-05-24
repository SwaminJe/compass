package fr.compass.core.user.dto;

import fr.compass.core.review.entity.ReviewEntity;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ProfileReviewResponse {
    private UUID id;
    private ReviewEntity.ReviewType type;
    private LocalDate dateStart;
    private LocalDate dateEnd;
    private Float ratingGlobal;
    private String content;

    private Boolean anonymous;
    private ReviewEntity.ReviewStatus status;
    private String rejectionReason;

    private String entityName;
}
