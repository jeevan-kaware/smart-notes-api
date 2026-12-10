
package com.jeevan.smart_notes_api.action.dto.response;

import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.entity.ActionType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ActionResponse(
        Long id,
        Long noteId,
        ActionType actionType,
        String title,
        String description,
        String sourceEvidence,
        String rawDeadlineText,
        LocalDate dueDate,
        Double confidence,
        ActionStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime reviewedAt,
        LocalDateTime completedAt,
        String reviewNote
) {}
