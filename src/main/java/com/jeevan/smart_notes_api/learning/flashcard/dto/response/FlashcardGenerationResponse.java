package com.jeevan.smart_notes_api.learning.flashcard.dto.response;

import java.util.List;

public record FlashcardGenerationResponse(
        Long noteId,
        int requestedCount,
        int generatedCount,
        List<FlashcardResponse> flashcards
) {
}