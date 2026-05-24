package fr.compass.graph.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchResponse {
    private Long id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;
    private String type;
}
