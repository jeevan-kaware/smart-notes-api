
package com.jeevan.smart_notes_api.learning.flashcard.dto.response;

import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;

import java.time.LocalDateTime;

public record FlashcardReviewResponse(
        Long id,
        Long flashcardId,
        ReviewStatus status,
        LocalDateTime reviewedAt
) {
}
