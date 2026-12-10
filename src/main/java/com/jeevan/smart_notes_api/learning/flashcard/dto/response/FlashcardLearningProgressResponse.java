
package com.jeevan.smart_notes_api.learning.flashcard.dto.response;

public record FlashcardLearningProgressResponse(
        Long totalReviews,
        Long knowCount,
        Long dontKnowCount,
        double accuracyPercentage
) {
}
