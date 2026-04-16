package fr.compass.graph.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SchoolResponse {
    private Long id;
    private String name;
    private String city;
    private String country;
}