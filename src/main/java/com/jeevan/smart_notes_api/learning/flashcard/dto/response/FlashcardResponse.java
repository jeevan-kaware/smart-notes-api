package com.jeevan.smart_notes_api.learning.flashcard.dto.response;

import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardDifficulty;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;

import java.time.LocalDateTime;

public record FlashcardResponse(
        Long id,
        Long noteId,
        String question,
        String answer,
        String sourceEvidence,
        FlashcardDifficulty difficulty,
        FlashcardStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}