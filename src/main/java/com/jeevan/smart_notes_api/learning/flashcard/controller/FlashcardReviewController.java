
package com.jeevan.smart_notes_api.learning.flashcard.controller;

import com.jeevan.smart_notes_api.learning.flashcard.dto.request.FlashcardReviewRequest;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardLearningProgressResponse;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardReviewResponse;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.WeakTopicResponse;
import com.jeevan.smart_notes_api.learning.flashcard.service.FlashcardReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flashcards")
public class FlashcardReviewController {

    private final FlashcardReviewService reviewService;

    public FlashcardReviewController(
            FlashcardReviewService reviewService
    ) {
        this.reviewService = reviewService;
    }

    @PostMapping("/{flashcardId}/review")
    public ResponseEntity<FlashcardReviewResponse> submitReview(
            @PathVariable Long flashcardId,
            @Valid @RequestBody FlashcardReviewRequest request,
            Authentication authentication
    ) {
        FlashcardReviewResponse response = reviewService.submitReview(
                flashcardId,
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{flashcardId}/reviews")
    public ResponseEntity<java.util.List<FlashcardReviewResponse>> getReviewHistory(
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                reviewService.getReviewHistory(
                        flashcardId,
                        authentication.getName()
                )
        );
    }
    @GetMapping("/progress")
    public ResponseEntity<FlashcardLearningProgressResponse> getLearningProgress(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                reviewService.getLearningProgress(authentication.getName())
        );
    }

    @GetMapping("/weak-topics")
    public ResponseEntity<List<WeakTopicResponse>> getWeakTopics(
            Authentication authentication) {

        return ResponseEntity.ok(
                reviewService.getWeakTopics(authentication.getName())
        );
    }


}
