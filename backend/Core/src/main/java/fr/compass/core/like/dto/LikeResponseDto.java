package fr.compass.core.like.dto;

import fr.compass.core.like.entity.LikeEntity;
import java.time.LocalDateTime;
import java.util.UUID;

public class LikeResponseDto {
    public UUID id;
    public String userId;
    public String type;
    public UUID targetId;
    public LocalDateTime createdAt;

    public static LikeResponseDto fromEntity(LikeEntity like) {
        LikeResponseDto dto = new LikeResponseDto();
        dto.id = like.getId();
        dto.userId = like.getUserId();
        dto.createdAt = like.getCreatedAt();

        if (like.getSchool() != null) {
            dto.type = "school";
            dto.targetId = like.getSchool().getId();
        } else if (like.getCompany() != null) {
            dto.type = "company";
            dto.targetId = like.getCompany().getId();
        }

        return dto;
    }
}