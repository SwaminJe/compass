package fr.compass.core.company.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CompanyCardResponse {
    private UUID id;
    private String name;
    private String image;
    private String city;
    private String sector;
    private String[] keyPoints;
    private String description;
    private Float ratingAvg;
    private Integer reviewCount;
    private Float ratingAtmosphere;
    private Float ratingSupervision;
    private Float ratingTasks;
}
