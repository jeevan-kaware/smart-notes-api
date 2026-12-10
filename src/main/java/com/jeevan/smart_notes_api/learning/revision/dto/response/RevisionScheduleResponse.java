
package com.jeevan.smart_notes_api.learning.revision.dto.response;

import java.time.LocalDateTime;

public record RevisionScheduleResponse(
        Long id,
        Long flashcardId,
        String question,
        String answer,
        int consecutiveCorrect,
        LocalDateTime lastReviewedAt,
        LocalDateTime nextReviewAt,
        boolean due,
        boolean completed
) {}
