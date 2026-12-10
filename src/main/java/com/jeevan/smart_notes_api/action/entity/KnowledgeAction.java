
package com.jeevan.smart_notes_api.action.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "knowledge_actions",
        indexes = {
                @Index(name = "idx_action_user_note", columnList = "user_id, note_id"),
                @Index(name = "idx_action_user_status", columnList = "user_id, status"),
                @Index(name = "idx_action_due_date", columnList = "user_id, due_date")
        }
)
public class KnowledgeAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "note_id", nullable = false)
    private Long noteId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActionType actionType;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_evidence", nullable = false, columnDefinition = "TEXT")
    private String sourceEvidence;

    @Column(name = "raw_deadline_text", length = 300)
    private String rawDeadlineText;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column
    private Double confidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActionStatus status = ActionStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = ActionStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    @Column(name = "review_note", length = 2000)
    private String reviewNote;

    public String getReviewNote() {
        return reviewNote;
    }

    public void setReviewNote(String reviewNote) {
        this.reviewNote = reviewNote;
    }

    public Long getId() { return id; }
    public Long getNoteId() { return noteId; }
    public Long getUserId() { return userId; }
    public ActionType getActionType() { return actionType; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSourceEvidence() { return sourceEvidence; }
    public String getRawDeadlineText() { return rawDeadlineText; }
    public LocalDate getDueDate() { return dueDate; }
    public Double getConfidence() { return confidence; }
    public ActionStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void setNoteId(Long noteId) { this.noteId = noteId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setActionType(ActionType actionType) { this.actionType = actionType; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setSourceEvidence(String sourceEvidence) { this.sourceEvidence = sourceEvidence; }
    public void setRawDeadlineText(String rawDeadlineText) { this.rawDeadlineText = rawDeadlineText; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
    public void setStatus(ActionStatus status) { this.status = status; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
