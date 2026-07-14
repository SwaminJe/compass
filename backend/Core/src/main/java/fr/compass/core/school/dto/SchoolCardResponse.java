package fr.compass.core.school.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class SchoolCardResponse {
    private UUID id;
    private String name;
    private String image;
    private String city;
    private String[] domains;
    private String [] keyPoints;
    private String description;
    private Float ratingAvg;
    private Integer reviewCount;
    private Float ratingCourses;
    private Float ratingJobMarket;
    private Float ratingTeaching;
    private Float ratingWorkload;
    private Float ratingFaculty;
}
