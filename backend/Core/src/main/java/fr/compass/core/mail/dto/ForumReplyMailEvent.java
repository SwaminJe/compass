package fr.compass.core.mail.dto;

public record ForumReplyMailEvent(
        String recipientUid,
        String replierUid,
        boolean anonymous,
        String threadTitle,
        String establishmentName,
        String content
) {}
