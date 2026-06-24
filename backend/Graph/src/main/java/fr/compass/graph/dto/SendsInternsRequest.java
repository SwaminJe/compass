package fr.compass.graph.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SendsInternsRequest {
    private String schoolId;
    private String companyId;
}