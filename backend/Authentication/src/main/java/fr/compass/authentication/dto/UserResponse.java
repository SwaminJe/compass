package fr.compass.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private String uid;
    private String email;
    private String displayName;
    private String role;
    private String profilePicture;
    private String description;
    private String birthDate;
    private String gender;
    private String currentJobPosition;
}