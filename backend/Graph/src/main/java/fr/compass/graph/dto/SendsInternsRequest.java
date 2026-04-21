package fr.compass.graph.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SendsInternsRequest {
    private Long schoolId;
    private Long companyId;
}