package fr.compass.graph.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {
    private String id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;
    private String type;
}
