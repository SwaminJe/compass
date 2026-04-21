package fr.compass.graph.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SchoolResponse {
    private Long id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;
}