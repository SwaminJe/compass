package fr.compass.authentication.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String email;
}
