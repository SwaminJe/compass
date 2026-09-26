package fr.compass.core.forum.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ForumMessageResponse {
    private UUID id;
    private String userId;
    private String displayName;
    private String content;
    private LocalDateTime createdAt;
    private Boolean isFirst;
    private Boolean anonymous;
}
