package fr.compass.core.forum.service;

import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.config.AuthService;
import fr.compass.core.forum.dto.ForumThreadRequest;
import fr.compass.core.forum.dto.ForumThreadResponse;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.entity.ForumMessageEntity;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.client.ModerationClient;
import fr.compass.core.review.dto.ModerationResult;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.user.service.DisplayNameService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class ForumThreadService {

    private static final String MODERATION_UNAVAILABLE_REASON = "Modération automatique indisponible, revue manuelle nécessaire.";
    @Inject
    ForumThreadRepository threadRepository;

    @Inject
    ForumMessageRepository messageRepository;

    @Inject
    AuthService authService;

    @Inject
    DisplayNameService displayNameService;

    @Inject
    ModerationClient moderationClient;

    public List<ForumThreadSummary> getThreadsBySchool(UUID schoolId) {
        return summarize(threadRepository.findBySchoolId(schoolId));
    }

    public List<ForumThreadSummary> getThreadsByCompany(UUID companyId) {
        return summarize(threadRepository.findByCompanyId(companyId));
    }

    /**
     * Builds the thread summaries with a fixed number of lookups (message counts, opening
     * message anonymity, author names), whatever the number of threads.
     */
    public List<ForumThreadSummary> summarize(List<ForumThreadEntity> threads) {
        if (threads.isEmpty()) return List.of();
        List<UUID> ids = threads.stream().map(ForumThreadEntity::getId).toList();
        Map<UUID, Long> counts = messageRepository.countVisibleByThreadIds(ids);
        Map<UUID, Boolean> anonymousByThread = messageRepository.firstMessageAnonymousByThreadIds(ids);
        Map<String, String> names = displayNameService.resolve(
                threads.stream()
                        .filter(t -> !anonymousByThread.getOrDefault(t.getId(), false))
                        .map(ForumThreadEntity::getUserId)
                        .toList());

        return threads.stream()
                .map(thread -> {
                    boolean anonymous = anonymousByThread.getOrDefault(thread.getId(), false);
                    return ForumThreadSummary.builder()
                            .id(thread.getId())
                            .userId(anonymous ? "anonymous" : thread.getUserId())
                            .displayName(DisplayNameService.nameFor(names, thread.getUserId(), anonymous))
                            .title(thread.getTitle())
                            .messageCount(counts.getOrDefault(thread.getId(), 0L).intValue())
                            .anonymous(anonymous)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ForumThreadResponse createThread(String authHeader, ForumThreadRequest dto) {
        String userId = authService.verifyUser(authHeader);

        ForumThreadEntity thread = new ForumThreadEntity();
        thread.setTitle(dto.getTitle());
        thread.setUserId(userId);

        String establishmentName;
        if (dto.getSchoolId() != null) {
            SchoolEntity school = SchoolEntity.findById(dto.getSchoolId());
            if (school == null) throw new WebApplicationException("School not found", 404);
            thread.setSchool(school);
            establishmentName = school.getName();
        } else if (dto.getCompanyId() != null) {
            CompanyEntity company = CompanyEntity.findById(dto.getCompanyId());
            if (company == null) throw new WebApplicationException("Company not found", 404);
            thread.setCompany(company);
            establishmentName = company.getName();
        } else {
            throw new WebApplicationException("Thread must be associated with a school or a company", 400);
        }

        String textToModerate = "Titre : " + dto.getTitle() + "\nMessage : " + dto.getContent();
        ModerationResult moderation = moderationClient.moderateForum(establishmentName, textToModerate);

        ForumThreadEntity.ThreadStatus threadStatus = resolveThreadStatus(moderation);
        ForumMessageEntity.MessageStatus messageStatus = resolveMessageStatus(moderation);
        String rejectionReason = resolveRejectionReason(moderation);

        thread.setStatus(threadStatus);
        threadRepository.persist(thread);

        ForumMessageEntity firstMessage = new ForumMessageEntity();
        firstMessage.setThread(thread);
        firstMessage.setUserId(userId);
        firstMessage.setContent(dto.getContent());
        firstMessage.setIsFirst(true);
        firstMessage.setAnonymous(dto.getAnonymous() != null && dto.getAnonymous());
        firstMessage.setStatus(messageStatus);
        firstMessage.setPendingSince(messageStatus == ForumMessageEntity.MessageStatus.pending ? LocalDateTime.now() : null);
        firstMessage.setRejectionReason(rejectionReason);
        firstMessage.setAiDecision(resolveAiDecision(moderation));
        firstMessage.setAiDecisionAt(moderation != null ? LocalDateTime.now() : null);
        messageRepository.persist(firstMessage);

        return mapToResponse(thread);
    }

    @Transactional
    public ForumThreadResponse updateThread(UUID id, String authHeader, ForumThreadRequest dto) {
        ForumThreadEntity thread = threadRepository.findByIdOptional(id)
                .orElseThrow(() -> new WebApplicationException("Thread not found", 404));

        checkOwnerOrAdmin(thread.getUserId(), authHeader);

        if (dto.getTitle() != null) {
            thread.setTitle(dto.getTitle());
        }
        thread.setUpdatedAt(LocalDateTime.now());

        ForumMessageEntity firstMessage = messageRepository.findFirstByThreadId(id)
                .orElseThrow(() -> new WebApplicationException("First message not found", 404));

        if (dto.getContent() != null) {
            firstMessage.setContent(dto.getContent());
        }

        if (dto.getAnonymous() != null) {
            firstMessage.setAnonymous(dto.getAnonymous());
        }

        return mapToResponse(thread);
    }

    @Transactional
    public void deleteThread(UUID id, String authHeader) {
        ForumThreadEntity thread = threadRepository.findByIdOptional(id)
                .orElseThrow(() -> new WebApplicationException("Thread not found", 404));

        checkOwnerOrAdmin(thread.getUserId(), authHeader);

        messageRepository.delete("thread.id", id);
        threadRepository.delete(thread);
    }

    public void checkOwnerOrAdmin(String ownerId, String authHeader) {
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

    private ForumThreadEntity.ThreadStatus resolveThreadStatus(ModerationResult moderation) {
        if (moderation == null) return ForumThreadEntity.ThreadStatus.pending;
        return switch (moderation.category()) {
            case "ok" -> ForumThreadEntity.ThreadStatus.visible;
            case "rejete" -> ForumThreadEntity.ThreadStatus.rejected;
            default -> ForumThreadEntity.ThreadStatus.pending;
        };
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

    private ForumThreadResponse mapToResponse(ForumThreadEntity entity) {
        ForumMessageEntity firstMessage = messageRepository.findFirstByThreadId(entity.getId()).orElse(null);
        boolean anonymous = firstMessage != null && firstMessage.getAnonymous() != null && firstMessage.getAnonymous();
        String content = firstMessage != null ? firstMessage.getContent() : "";

        return ForumThreadResponse.builder()
                .id(entity.getId())
                .userId(anonymous ? "anonymous" : entity.getUserId())
                .displayName(displayNameService.displayName(entity.getUserId(), anonymous))
                .schoolId(entity.getSchool() != null ? entity.getSchool().getId() : null)
                .companyId(entity.getCompany() != null ? entity.getCompany().getId() : null)
                .title(entity.getTitle())
                .content(content)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}