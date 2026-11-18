package fr.compass.core.forum.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GetUsersResult;
import com.google.firebase.auth.UserIdentifier;
import com.google.firebase.auth.UidIdentifier;
import com.google.firebase.auth.UserRecord;
import fr.compass.core.config.AuthService;
import fr.compass.core.forum.dto.*;
import fr.compass.core.forum.entity.ForumMessageEntity;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.mail.dto.ForumReplyMailEvent;
import fr.compass.core.mail.dto.MessagePendingMailEvent;
import fr.compass.core.review.client.ModerationClient;
import fr.compass.core.review.dto.ModerationResult;
import fr.compass.core.review.entity.ReportEntity;
import fr.compass.core.review.repository.ReportRepository;
import fr.compass.core.user.service.DisplayNameService;
import fr.compass.core.user.service.UserRoleService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class ForumMessageService {

    private static final String MODERATION_UNAVAILABLE_REASON = "Modération automatique indisponible, revue manuelle nécessaire.";
    private static final int REPORT_THRESHOLD = 3;

    @Inject
    ForumThreadRepository threadRepository;

    @Inject
    ForumMessageRepository messageRepository;

    @Inject
    AuthService authService;

    @Inject
    DisplayNameService displayNameService;

    @Inject
    UserRoleService userRoleService;

    @Inject
    ModerationClient moderationClient;

    @Inject
    ReportRepository reportRepository;

    @Inject
    Event<ForumReplyMailEvent> forumReplyMailEvent;

    @Inject
    Event<MessagePendingMailEvent> messagePendingMailEvent;

    public List<ForumMessageResponse> getMessagesByThread(UUID threadId) {
        List<ForumMessageEntity> messages = messageRepository.findByThreadId(threadId);
        // One Firebase lookup for every author of the thread.
        Map<String, String> names = displayNameService.resolve(messages.stream()
                .filter(m -> !Boolean.TRUE.equals(m.getAnonymous()))
                .map(ForumMessageEntity::getUserId)
                .toList());
        return messages.stream()
                .map(message -> mapToMessageResponse(message, names))
                .collect(Collectors.toList());
    }

    @Transactional
    public ForumMessageResponse createMessage(UUID threadId, String authHeader, ForumMessageRequest dto) {
        String userId = authService.verifyUser(authHeader);
        ForumThreadEntity thread = threadRepository.findByIdOptional(threadId)
                .orElseThrow(() -> new WebApplicationException("Thread not found", 404));

        String establishmentName = resolveEstablishmentName(thread);
        ModerationResult moderation = moderationClient.moderateForum(establishmentName, dto.getContent());

        ForumMessageEntity.MessageStatus status = resolveMessageStatus(moderation);
        String rejectionReason = resolveRejectionReason(moderation);

        ForumMessageEntity message = new ForumMessageEntity();
        message.setThread(thread);
        message.setUserId(userId);
        message.setContent(dto.getContent());
        message.setAnonymous(dto.getAnonymous() != null && dto.getAnonymous());
        message.setStatus(status);
        message.setPendingSince(status == ForumMessageEntity.MessageStatus.pending ? LocalDateTime.now() : null);
        message.setRejectionReason(rejectionReason);
        message.setAiDecision(resolveAiDecision(moderation));
        message.setAiDecisionAt(moderation != null ? LocalDateTime.now() : null);
        messageRepository.persist(message);

        thread.setUpdatedAt(LocalDateTime.now());

        if (status == ForumMessageEntity.MessageStatus.visible && !userId.equals(thread.getUserId())) {
            forumReplyMailEvent.fire(new ForumReplyMailEvent(
                    thread.getUserId(), userId, message.getAnonymous(), thread.getTitle(), establishmentName, message.getContent()));
        }

        return mapToMessageResponse(message);
    }

    @Transactional
    public ForumMessageResponse updateMessage(UUID messageId, String authHeader, ForumMessageRequest dto) {
        ForumMessageEntity message = messageRepository.findByIdOptional(messageId)
                .orElseThrow(() -> new WebApplicationException("Message not found", 404));

        checkOwnerOrAdmin(message.getUserId(), authHeader);

        if (dto.getContent() != null) {
            message.setContent(dto.getContent());
        }

        if (dto.getAnonymous() != null) {
            message.setAnonymous(dto.getAnonymous());
        }

        return mapToMessageResponse(message);
    }

    @Transactional
    public void deleteMessage(UUID messageId, String authHeader) {
        ForumMessageEntity message = messageRepository.findByIdOptional(messageId)
                .orElseThrow(() -> new WebApplicationException("Message not found", 404));

        if (message.getIsFirst()) {
            throw new WebApplicationException("Cannot delete the first message of a thread. Delete the thread instead.", 400);
        }

        checkOwnerOrAdmin(message.getUserId(), authHeader);

        messageRepository.delete(message);
    }

    @Transactional
    public void reportMessage(UUID messageId, ForumReportRequest request, String uid) {
        ForumMessageEntity message = messageRepository.findByIdOptional(messageId)
                .orElseThrow(() -> new WebApplicationException("Message not found", 404));

        ReportEntity report = new ReportEntity();
        report.setReporterId(uid);
        report.setMessageId(messageId);
        report.setReason(request.reason());
        reportRepository.persist(report);

        if (message.getStatus() != ForumMessageEntity.MessageStatus.visible) {
            return;
        }

        long distinctReporters = reportRepository.countDistinctReporterByMessageId(messageId);
        if (distinctReporters >= REPORT_THRESHOLD) {
            message.setStatus(ForumMessageEntity.MessageStatus.pending);
            message.setPendingSince(LocalDateTime.now());
            message.setRejectionReason(request.reason());

            if (message.getIsFirst()) {
                message.getThread().setStatus(ForumThreadEntity.ThreadStatus.pending);
            }

            ForumThreadEntity thread = message.getThread();
            messagePendingMailEvent.fire(new MessagePendingMailEvent(
                    message.getUserId(), thread.getTitle(), resolveEstablishmentName(thread), message.getContent(), message.getIsFirst()));
        }
    }

    @Transactional
    public void updateMessageStatus(UUID messageId, String status, String reason) {
        ForumMessageEntity message = messageRepository.findByIdOptional(messageId)
                .orElseThrow(() -> new WebApplicationException("Message not found", 404));

        ForumMessageEntity.MessageStatus newStatus;
        try {
            newStatus = ForumMessageEntity.MessageStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException("Invalid status", 400);
        }

        if (newStatus != ForumMessageEntity.MessageStatus.visible && newStatus != ForumMessageEntity.MessageStatus.rejected) {
            throw new WebApplicationException("Status must be visible or rejected", 400);
        }

        if (message.getStatus() == ForumMessageEntity.MessageStatus.pending) {
            message.setAdminDecisionAt(LocalDateTime.now());
        }
        message.setStatus(newStatus);

        if (newStatus == ForumMessageEntity.MessageStatus.visible) {
            message.setRejectionReason(null);
            reportRepository.deleteByMessageId(messageId);
        } else {
            message.setRejectionReason(reason);
        }

        if (message.getIsFirst()) {
            message.getThread().setStatus(ForumThreadEntity.ThreadStatus.valueOf(newStatus.name()));
        }
    }

    public PagedModeratedForumMessageResponse getPendingMessages(int page, int size) {
        return getModeratedMessages(ForumMessageEntity.MessageStatus.pending, page, size);
    }

    public PagedModeratedForumMessageResponse getRejectedMessages(int page, int size) {
        return getModeratedMessages(ForumMessageEntity.MessageStatus.rejected, page, size);
    }

    public ForumModerationStatsResponse getModerationStats() {
        double avgTime = messageRepository.getAverageDecisionTimeSeconds();
        double avgAdminTime = messageRepository.getAverageAdminDecisionTimeSeconds();
        long aiValidatedCount = messageRepository.countByAiDecision(ForumMessageEntity.AiDecision.ok);
        long incertainTotalCount = messageRepository.countByAiDecision(ForumMessageEntity.AiDecision.incertain);
        long incertainValidatedCount = messageRepository.countByAiDecisionAndStatus(
                ForumMessageEntity.AiDecision.incertain, ForumMessageEntity.MessageStatus.visible);

        return new ForumModerationStatsResponse(avgTime, avgAdminTime, aiValidatedCount, incertainValidatedCount, incertainTotalCount);
    }

    private PagedModeratedForumMessageResponse getModeratedMessages(ForumMessageEntity.MessageStatus status, int page, int size) {
        List<ForumMessageEntity> rows = messageRepository.findByStatusPaged(status, page, size);
        boolean hasNext = rows.size() > size;
        List<ForumMessageEntity> slice = hasNext ? rows.subList(0, size) : rows;

        List<UUID> messageIds = slice.stream().map(ForumMessageEntity::getId).toList();
        Map<UUID, List<ReportEntity>> reportsByMessage = reportRepository.findByMessageIds(messageIds).stream()
                .collect(Collectors.groupingBy(ReportEntity::getMessageId));

        List<String> userIds = slice.stream().map(ForumMessageEntity::getUserId).toList();
        Map<String, String> displayNames = displayNameService.resolve(userIds);
        Set<String> bannedUids = userRoleService.bannedAmong(userIds);

        List<ModeratedForumMessageResponse> items = slice.stream()
                .map(message -> toModeratedResponse(
                        message,
                        reportsByMessage.getOrDefault(message.getId(), List.of()),
                        displayNames,
                        bannedUids))
                .toList();

        return new PagedModeratedForumMessageResponse(items, hasNext);
    }

    private ModeratedForumMessageResponse toModeratedResponse(ForumMessageEntity message, List<ReportEntity> reports, Map<String, String> displayNames, Set<String> bannedUids) {
        long reportCount = reports.stream().map(ReportEntity::getReporterId).distinct().count();
        List<String> reportReasons = reports.stream().map(ReportEntity::getReason).toList();
        String authorName = message.getUserId() != null
                ? displayNames.getOrDefault(message.getUserId(), "Anonymous")
                : "Anonymous";

        ForumThreadEntity thread = message.getThread();

        return new ModeratedForumMessageResponse(
                message.getId(),
                message.getContent(),
                authorName,
                message.getUserId(),
                bannedUids.contains(message.getUserId()),
                reportCount,
                resolveEstablishmentName(thread),
                thread.getTitle(),
                Boolean.TRUE.equals(message.getIsFirst()),
                message.getRejectionReason(),
                message.getAiDecision() != null ? message.getAiDecision().name() : null,
                reportReasons
        );
    }

    private String resolveEstablishmentName(ForumThreadEntity thread) {
        return thread.getSchool() != null ? thread.getSchool().getName() : thread.getCompany().getName();
    }

    private void checkOwnerOrAdmin(String ownerId, String authHeader) {
        String requesterId = authService.verifyNotBanned(authHeader);
        if (requesterId.equals(ownerId)) {
            return;
        }

        try {
            authService.verifyAdmin(authHeader);
        } catch (WebApplicationException e) {
            throw new WebApplicationException("Access denied: You are not the owner or an admin", 403);
        }
    }

    private ForumMessageEntity.MessageStatus resolveMessageStatus(ModerationResult moderation) {
        if (moderation == null) return ForumMessageEntity.MessageStatus.pending;
        return switch (moderation.category()) {
            case "ok" -> ForumMessageEntity.MessageStatus.visible;
            case "rejete" -> ForumMessageEntity.MessageStatus.rejected;
            default -> ForumMessageEntity.MessageStatus.pending;
        };
    }

    private String resolveRejectionReason(ModerationResult moderation) {
        if (moderation == null) return MODERATION_UNAVAILABLE_REASON;
        if ("ok".equals(moderation.category())) return null;
        return moderation.reason();
    }

    private ForumMessageEntity.AiDecision resolveAiDecision(ModerationResult moderation) {
        if (moderation == null) return null;
        return ForumMessageEntity.AiDecision.valueOf(moderation.category());
    }

    private ForumMessageResponse mapToMessageResponse(ForumMessageEntity entity) {
        return mapToMessageResponse(entity, displayNameService.resolve(List.of(entity.getUserId())));
    }

    private ForumMessageResponse mapToMessageResponse(ForumMessageEntity entity, Map<String, String> names) {
        boolean anonymous = entity.getAnonymous() != null && entity.getAnonymous();
        return ForumMessageResponse.builder()
                .id(entity.getId())
                .userId(anonymous ? "anonymous" : entity.getUserId())
                .displayName(DisplayNameService.nameFor(names, entity.getUserId(), anonymous))
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .isFirst(entity.getIsFirst())
                .anonymous(anonymous)
                .build();
    }
}