package fr.compass.core.forum.service;

import fr.compass.core.config.AuthService;
import fr.compass.core.forum.dto.ForumMessageRequest;
import fr.compass.core.forum.dto.ForumMessageResponse;
import fr.compass.core.forum.entity.ForumMessageEntity;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.school.service.SchoolService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class ForumMessageService {

    @Inject
    ForumThreadRepository threadRepository;

    @Inject
    ForumMessageRepository messageRepository;

    @Inject
    AuthService authService;

    @Inject
    SchoolService schoolService;

    public List<ForumMessageResponse> getMessagesByThread(UUID threadId) {
        return messageRepository.findByThreadId(threadId).stream()
                .map(this::mapToMessageResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ForumMessageResponse createMessage(UUID threadId, String authHeader, ForumMessageRequest dto) {
        String userId = authService.verifyUser(authHeader);
        ForumThreadEntity thread = threadRepository.findByIdOptional(threadId)
                .orElseThrow(() -> new WebApplicationException("Thread not found", 404));

        ForumMessageEntity message = new ForumMessageEntity();
        message.setThread(thread);
        message.setUserId(userId);
        message.setContent(dto.getContent());
        message.setAnonymous(dto.getAnonymous() != null && dto.getAnonymous());
        message.setStatus(ForumMessageEntity.MessageStatus.visible);
        messageRepository.persist(message);

        thread.setUpdatedAt(LocalDateTime.now());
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

    private void checkOwnerOrAdmin(String ownerId, String authHeader) {
        String requesterId = authService.verifyToken(authHeader);
        if (requesterId.equals(ownerId)) {
            return;
        }

        try {
            authService.verifyAdmin(authHeader);
        } catch (WebApplicationException e) {
            throw new WebApplicationException("Access denied: You are not the owner or an admin", 403);
        }
    }

    private ForumMessageResponse mapToMessageResponse(ForumMessageEntity entity) {
        boolean anonymous = entity.getAnonymous() != null && entity.getAnonymous();
        return ForumMessageResponse.builder()
                .id(entity.getId())
                .userId(anonymous ? "anonymous" : entity.getUserId())
                .displayName(schoolService.getDisplayName(entity.getUserId(), anonymous))
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .isFirst(entity.getIsFirst())
                .anonymous(anonymous)
                .build();
    }
}
