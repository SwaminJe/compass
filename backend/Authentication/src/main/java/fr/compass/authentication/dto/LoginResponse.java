package fr.compass.authentication.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String refreshToken;
    private String uid;
    private String email;
    private String displayName;
    private String role;
}