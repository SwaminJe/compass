package fr.compass.graph.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReviewResponse {
    private String studentUid;
    private Long companyId;
    private String companyName;
    private Long schoolId;
    private String schoolName;
    private Integer rating;
    private String comment;
    private Integer year;
}