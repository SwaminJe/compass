package fr.compass.graph.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SendsInternsResponse {
    private Long id;
    private Long schoolId;
    private String schoolName;
    private Long companyId;
    private String companyName;
    private Integer weight;
}