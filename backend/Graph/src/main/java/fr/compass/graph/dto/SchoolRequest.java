package fr.compass.graph.dto;

import lombok.Data;

@Data
public class SchoolRequest {
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;
}