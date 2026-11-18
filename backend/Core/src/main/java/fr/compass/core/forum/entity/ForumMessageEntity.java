package fr.compass.core.forum.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "forum_messages")
public class ForumMessageEntity extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "thread_id", nullable = false)
    private ForumThreadEntity thread;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_first", nullable = false)
    private Boolean isFirst = false;

    @Column(name = "report_count", nullable = false)
    private Integer reportCount = 0;

    @Column(name = "ai_confidence")
    private Float aiConfidence;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "ai_decision")
    private AiDecision aiDecision;

    @Column(name = "ai_decision_at")
    private LocalDateTime aiDecisionAt;

    @Column(name = "pending_since")
    private LocalDateTime pendingSince;

    @Column(name = "admin_decision_at")
    private LocalDateTime adminDecisionAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false)
    private MessageStatus status = MessageStatus.pending;

    @Column(name = "anonymous", nullable = false)
    private Boolean anonymous = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum MessageStatus {
        pending, visible, hidden, rejected
    }

    public enum AiDecision {
        ok, incertain, rejete
    }
}