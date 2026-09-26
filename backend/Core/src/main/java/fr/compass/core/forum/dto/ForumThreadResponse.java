package fr.compass.core.forum.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ForumThreadResponse {
    private UUID id;
    private String userId;
    private String displayName;
    private UUID schoolId;
    private UUID companyId;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
