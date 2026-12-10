
package com.jeevan.smart_notes_api.learning.flashcard.dto.request;

import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import jakarta.validation.constraints.NotNull;

public record FlashcardReviewRequest(
        @NotNull(message = "Review status is required")
        ReviewStatus status
) {
}
