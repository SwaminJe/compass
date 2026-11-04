package fr.compass.core.user.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ProfileResponse {
    private String uid;
    private String displayName;
    private String profilePicture;
    private String description;
    private String birthDate;
    private String gender;
    private String currentJobPosition;
    private List<UserSchoolResponse> schools;
    private List<UserCompanyResponse> companies;
    private List<ProfileReviewResponse> reviews;
    private List<ProfileMessageResponse> messages;
}
