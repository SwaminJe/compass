package fr.compass.core.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class UserCompanyResponse {
    private UUID companyId;
    private String companyName;
    private LocalDate dateStart;
    private LocalDate dateEnd;
}
