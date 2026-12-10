
package com.jeevan.smart_notes_api.learning.flashcard.repository;

import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardReviewRepository
        extends JpaRepository<FlashcardReview, Long> {

    List<FlashcardReview> findByFlashcardIdAndUserIdOrderByReviewedAtDesc(
            Long flashcardId,
            Long userId
    );

    List<FlashcardReview> findByUserIdOrderByReviewedAtDesc(
            Long userId
    );

    long countByUserIdAndStatus(
            Long userId,
            com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus status
    );

    long countByFlashcardIdAndUserIdAndStatus(
            Long flashcardId,
            Long userId,
            com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus status
    );
}
