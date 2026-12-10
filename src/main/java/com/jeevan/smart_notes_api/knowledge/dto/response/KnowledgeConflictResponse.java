package com.jeevan.smart_notes_api.knowledge.dto.response;

import com.jeevan.smart_notes_api.knowledge.entity.ConflictStatus;

import java.time.LocalDateTime;

public record KnowledgeConflictResponse(
        Long id,
        Long noteId,
        Long claimAId,
        Long claimBId,
        String claimAText,
        String claimBText,
        String evidenceA,
        String evidenceB,
        String conflictType,
        String explanation,
        ConflictStatus status,
        String reviewNote,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {}