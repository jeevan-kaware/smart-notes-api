package com.jeevan.smart_notes_api.knowledge.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "knowledge_conflicts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_conflict_claim_pair",
                        columnNames = {
                                "user_id",
                                "claim_a_id",
                                "claim_b_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_conflict_note_user",
                        columnList = "note_id,user_id"
                )
        }
)
public class KnowledgeConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "note_id", nullable = false)
    private Long noteId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "claim_a_id", nullable = false)
    private Long claimAId;

    @Column(name = "claim_b_id", nullable = false)
    private Long claimBId;

    @Column(name = "claim_a_text", nullable = false, columnDefinition = "TEXT")
    private String claimAText;

    @Column(name = "claim_b_text", nullable = false, columnDefinition = "TEXT")
    private String claimBText;

    @Column(name = "evidence_a", nullable = false, columnDefinition = "TEXT")
    private String evidenceA;

    @Column(name = "evidence_b", nullable = false, columnDefinition = "TEXT")
    private String evidenceB;

    @Column(name = "conflict_type", nullable = false, length = 100)
    private String conflictType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ConflictStatus status = ConflictStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String reviewNote;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = ConflictStatus.PENDING;
        }
    }

    public Long getId() {
        return id;
    }

    public Long getNoteId() {
        return noteId;
    }

    public void setNoteId(Long noteId) {
        this.noteId = noteId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getClaimAId() {
        return claimAId;
    }

    public void setClaimAId(Long claimAId) {
        this.claimAId = claimAId;
    }

    public Long getClaimBId() {
        return claimBId;
    }

    public void setClaimBId(Long claimBId) {
        this.claimBId = claimBId;
    }

    public String getClaimAText() {
        return claimAText;
    }

    public void setClaimAText(String claimAText) {
        this.claimAText = claimAText;
    }

    public String getClaimBText() {
        return claimBText;
    }

    public void setClaimBText(String claimBText) {
        this.claimBText = claimBText;
    }

    public String getEvidenceA() {
        return evidenceA;
    }

    public void setEvidenceA(String evidenceA) {
        this.evidenceA = evidenceA;
    }

    public String getEvidenceB() {
        return evidenceB;
    }

    public void setEvidenceB(String evidenceB) {
        this.evidenceB = evidenceB;
    }

    public String getConflictType() {
        return conflictType;
    }

    public void setConflictType(String conflictType) {
        this.conflictType = conflictType;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public ConflictStatus getStatus() {
        return status;
    }

    public void setStatus(ConflictStatus status) {
        this.status = status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public void setReviewNote(String reviewNote) {
        this.reviewNote = reviewNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}