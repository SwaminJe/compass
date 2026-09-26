package fr.compass.core.forum.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ForumThreadSummary {
    private UUID id;
    private String userId;
    private String displayName;
    private String title;
    private Integer messageCount;
    private Boolean anonymous;
}
