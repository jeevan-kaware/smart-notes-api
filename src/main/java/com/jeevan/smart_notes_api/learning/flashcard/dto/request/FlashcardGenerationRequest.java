package com.jeevan.smart_notes_api.learning.flashcard.dto.request;

import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardDifficulty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record FlashcardGenerationRequest(

        @Min(value = 1, message = "Minimum 1 flashcard is required")
        @Max(value = 30, message = "Maximum 30 flashcards allowed per request")
        Integer count,

        FlashcardDifficulty difficulty

) {
}