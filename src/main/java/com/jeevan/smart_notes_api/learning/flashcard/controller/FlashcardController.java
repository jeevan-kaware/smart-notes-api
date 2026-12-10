
package com.jeevan.smart_notes_api.learning.flashcard.controller;

import com.jeevan.smart_notes_api.learning.flashcard.dto.request.FlashcardGenerationRequest;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardGenerationResponse;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardResponse;
import com.jeevan.smart_notes_api.learning.flashcard.service.FlashcardGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes/{noteId}/flashcards")
public class FlashcardController {

    private final FlashcardGenerationService flashcardGenerationService;

    public FlashcardController(
            FlashcardGenerationService flashcardGenerationService
    ) {
        this.flashcardGenerationService = flashcardGenerationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<FlashcardGenerationResponse> generateFlashcards(
            @PathVariable Long noteId,
            @Valid @RequestBody(required = false)
            FlashcardGenerationRequest request,
            Authentication authentication
    ) {
        FlashcardGenerationResponse response =
                flashcardGenerationService.generateFlashcards(
                        noteId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FlashcardResponse>> getFlashcards(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        List<FlashcardResponse> response =
                flashcardGenerationService.getFlashcardsByNote(
                        noteId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
    @PatchMapping("/{flashcardId}/archive")
    public ResponseEntity<FlashcardResponse> archiveFlashcard(
            @PathVariable Long noteId,
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        FlashcardResponse response =
                flashcardGenerationService.archiveFlashcard(
                        flashcardId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{flashcardId}/restore")
    public ResponseEntity<FlashcardResponse> restoreFlashcard(
            @PathVariable Long noteId,
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        FlashcardResponse response =
                flashcardGenerationService.restoreFlashcard(
                        flashcardId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{flashcardId}")
    public ResponseEntity<Void> deleteFlashcard(
            @PathVariable Long noteId,
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        flashcardGenerationService.deleteFlashcard(
                flashcardId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
