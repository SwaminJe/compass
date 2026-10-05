package fr.compass.core.forum.dto;

import java.util.List;
import java.util.UUID;

public record ModeratedForumMessageResponse(
        UUID id,
        String content,
        String authorName,
        long reportCount,
        String establishmentName,
        String threadTitle,
        String aiReason,
        List<String> reportReasons
) {}