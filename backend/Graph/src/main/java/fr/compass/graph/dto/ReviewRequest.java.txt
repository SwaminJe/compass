package fr.compass.graph.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ReviewRequest {
    private Long companyId;
    private Long schoolId;

    @Min(1)
    @Max(5)
    private Integer rating;

    private String comment;
    private Integer year;
}