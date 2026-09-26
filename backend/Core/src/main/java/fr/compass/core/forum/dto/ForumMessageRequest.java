package fr.compass.core.forum.dto;

import lombok.Data;

@Data
public class ForumMessageRequest {
    private String content;
    private Boolean anonymous;
}
