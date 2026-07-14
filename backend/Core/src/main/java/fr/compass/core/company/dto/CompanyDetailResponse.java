package fr.compass.core.company.dto;

import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.entity.ForumThreadEntity;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CompanyDetailResponse {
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
    private List<InternshipReviewSummary> reviews;
    private List<ForumThreadSummary> forum;
}
