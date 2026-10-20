package fr.compass.core.mail.dto;

public record MessagePendingMailEvent(
        String recipientUid,
        String threadTitle,
        String establishmentName,
        String content,
        boolean threadHidden
) {}
