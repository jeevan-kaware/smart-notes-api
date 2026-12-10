
package com.jeevan.smart_notes_api.learning.flashcard.dto.response;

public record WeakTopicResponse(
        Long noteId,
        String topic,
        Long totalReviews,
        Long knowCount,
        Long dontKnowCount,
        double weaknessPercentage,
        boolean weak
) {}
