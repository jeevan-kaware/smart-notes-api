
package com.jeevan.smart_notes_api.learning.revision.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "revision_schedules",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_revision_flashcard_user",
                        columnNames = {"flashcard_id", "user_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_revision_due",
                        columnList = "user_id, next_review_at"
                )
        }
)
public class RevisionSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flashcard_id", nullable = false)
    private Long flashcardId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private int consecutiveCorrect = 0;

    @Column(name = "next_review_at", nullable = false)
    private LocalDateTime nextReviewAt;

    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;

    @Column(nullable = false)
    private boolean completed = false;

    public RevisionSchedule() {}

    @PrePersist
    public void onCreate() {
        if (nextReviewAt == null) {
            nextReviewAt = LocalDateTime.now().plusDays(1);
        }
    }

    public Long getId() {
        return id;
    }

    public Long getFlashcardId() {
        return flashcardId;
    }

    public void setFlashcardId(Long flashcardId) {
        this.flashcardId = flashcardId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getConsecutiveCorrect() {
        return consecutiveCorrect;
    }

    public void setConsecutiveCorrect(int consecutiveCorrect) {
        this.consecutiveCorrect = consecutiveCorrect;
    }

    public LocalDateTime getNextReviewAt() {
        return nextReviewAt;
    }

    public void setNextReviewAt(LocalDateTime nextReviewAt) {
        this.nextReviewAt = nextReviewAt;
    }

    public LocalDateTime getLastReviewedAt() {
        return lastReviewedAt;
    }

    public void setLastReviewedAt(LocalDateTime lastReviewedAt) {
        this.lastReviewedAt = lastReviewedAt;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
