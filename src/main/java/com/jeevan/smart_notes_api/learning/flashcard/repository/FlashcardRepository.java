package com.jeevan.smart_notes_api.learning.flashcard.repository;

import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FlashcardRepository
        extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByNoteIdAndUserIdOrderByCreatedAtDesc(
            Long noteId,
            Long userId
    );

    List<Flashcard> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId,
            FlashcardStatus status
    );

    Optional<Flashcard> findByIdAndUserId(
            Long id,
            Long userId
    );

    boolean existsByNoteIdAndUserIdAndQuestionIgnoreCaseAndSourceEvidence(
            Long noteId,
            Long userId,
            String question,
            String sourceEvidence
    );
    boolean existsByNoteIdAndUserIdAndSourceEvidence(
            Long noteId,
            Long userId,
            String sourceEvidence
    );
}