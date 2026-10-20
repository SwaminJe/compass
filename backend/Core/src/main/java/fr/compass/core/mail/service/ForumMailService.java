package fr.compass.core.mail.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserRecord;
import fr.compass.core.mail.client.BrevoClient;
import fr.compass.core.mail.dto.ForumReplyMailEvent;
import fr.compass.core.mail.dto.MessagePendingMailEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class ForumMailService {
    private static final Logger LOG = Logger.getLogger(ForumMailService.class);
    private static final String ANONYMOUS_REPLIER_NAME = "Un membre de Compass";
    private static final int EXCERPT_LENGTH = 200;

    @Inject
    BrevoClient brevoClient;

    @ConfigProperty(name = "mail.template.forum-reply")
    Optional<Long> forumReplyTemplateId;

    @ConfigProperty(name = "mail.template.message-pending")
    Optional<Long> messagePendingTemplateId;

    void onForumReply(@Observes(during = TransactionPhase.AFTER_SUCCESS) ForumReplyMailEvent event) {
        if (!brevoClient.isEnabled() || event.recipientUid() == null) return;

        try {
            UserRecord recipient = FirebaseAuth.getInstance().getUser(event.recipientUid());

            Map<String, Object> params = new HashMap<>();
            params.put("RECIPIENT_NAME", orEmpty(recipient.getDisplayName()));
            params.put("REPLIER_NAME", resolveReplierName(event));
            params.put("THREAD_TITLE", orEmpty(event.threadTitle()));
            params.put("ESTABLISHMENT_NAME", orEmpty(event.establishmentName()));
            params.put("REPLY_EXCERPT", excerpt(event.content()));

            brevoClient.sendTemplate(event.recipientUid(), recipient.getEmail(), recipient.getDisplayName(), forumReplyTemplateId, params);
        } catch (Exception e) {
            LOG.errorf("Failed to prepare forum reply mail for user %s: %s", event.recipientUid(), e.getClass().getSimpleName());
        }
    }

    void onMessagePending(@Observes(during = TransactionPhase.AFTER_SUCCESS) MessagePendingMailEvent event) {
        if (!brevoClient.isEnabled() || event.recipientUid() == null) return;

        try {
            UserRecord recipient = FirebaseAuth.getInstance().getUser(event.recipientUid());

            Map<String, Object> params = new HashMap<>();
            params.put("RECIPIENT_NAME", orEmpty(recipient.getDisplayName()));
            params.put("THREAD_TITLE", orEmpty(event.threadTitle()));
            params.put("ESTABLISHMENT_NAME", orEmpty(event.establishmentName()));
            params.put("MESSAGE_EXCERPT", excerpt(event.content()));
            params.put("THREAD_HIDDEN", event.threadHidden());

            brevoClient.sendTemplate(event.recipientUid(), recipient.getEmail(), recipient.getDisplayName(), messagePendingTemplateId, params);
        } catch (Exception e) {
            LOG.errorf("Failed to prepare pending message mail for user %s: %s", event.recipientUid(), e.getClass().getSimpleName());
        }
    }

    private String resolveReplierName(ForumReplyMailEvent event) {
        if (event.anonymous()) return ANONYMOUS_REPLIER_NAME;
        try {
            String name = FirebaseAuth.getInstance().getUser(event.replierUid()).getDisplayName();
            return (name != null && !name.isBlank()) ? name : ANONYMOUS_REPLIER_NAME;
        } catch (Exception e) {
            return ANONYMOUS_REPLIER_NAME;
        }
    }

    private String excerpt(String content) {
        if (content == null) return "";
        String trimmed = content.strip();
        if (trimmed.codePointCount(0, trimmed.length()) <= EXCERPT_LENGTH) return trimmed;
        return trimmed.substring(0, trimmed.offsetByCodePoints(0, EXCERPT_LENGTH)).strip() + "…";
    }

    private String orEmpty(String value) {
        return value != null ? value : "";
    }
}
