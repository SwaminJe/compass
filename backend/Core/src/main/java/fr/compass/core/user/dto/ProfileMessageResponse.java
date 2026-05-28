package fr.compass.core.user.dto;

import fr.compass.core.forum.entity.ForumMessageEntity;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ProfileMessageResponse {
    private UUID id;
    private String content;
    private String threadTitle;

    private ForumMessageEntity.MessageStatus status;
    private Boolean anonymous;

    private String entityName;

    private LocalDateTime createdAt;
}
