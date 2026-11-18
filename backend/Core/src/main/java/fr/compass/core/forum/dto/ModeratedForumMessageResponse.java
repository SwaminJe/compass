package fr.compass.core.forum.dto;

import java.util.List;
import java.util.UUID;

public record ModeratedForumMessageResponse(
        UUID id,
        String content,
        String authorName,
        String authorId,
        boolean authorBanned,
        long reportCount,
        String establishmentName,
        String threadTitle,
        boolean isFirst,
        String aiReason,
        String aiDecision,
        List<String> reportReasons
) {}