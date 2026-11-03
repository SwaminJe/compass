package fr.compass.authentication.dto;

import lombok.Data;

@Data
public class UpdateRequest {
    private String displayName;
    private String email;
    private String password;
    private String profilePicture;
}