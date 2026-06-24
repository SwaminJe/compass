package fr.compass.graph.dto;

import lombok.Data;

@Data
public class CompanyRequest {
    private String id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;
}