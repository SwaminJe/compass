package fr.compass.core.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class UserSchoolResponse {
    private UUID schoolId;
    private String schoolName;
    private LocalDate dateStart;
    private LocalDate dateEnd;
}
