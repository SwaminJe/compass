package fr.compass.core.forum.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class ForumThreadRequest {
    private String title;
    private String content;
    private UUID schoolId;
    private UUID companyId;
    private Boolean anonymous;
}
