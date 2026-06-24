package fr.compass.graph.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendsInternsResponse {
    private Long id;
    private String schoolId;
    private String schoolName;
    private String companyId;
    private String companyName;
    private Integer weight;
}