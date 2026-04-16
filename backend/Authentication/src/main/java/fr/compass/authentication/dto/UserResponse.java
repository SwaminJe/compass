package fr.compass.authentication.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private String uid;
    private String email;
    private String displayName;
    private String role;
}