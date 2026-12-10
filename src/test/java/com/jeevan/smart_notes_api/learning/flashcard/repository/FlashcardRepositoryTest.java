
package com.jeevan.smart_notes_api.learning.flashcard.repository;

import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardDifficulty;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FlashcardRepositoryTest {

    @Autowired
    private FlashcardRepository flashcardRepository;

    @Test
    void shouldSaveFlashcardSuccessfully() {
        Flashcard flashcard = createFlashcard(
                1L, 10L, "What is Java?", "Java is a programming language.",
                "Java is platform independent."
        );

        Flashcard saved = flashcardRepository.saveAndFlush(flashcard);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNoteId()).isEqualTo(1L);
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getQuestion()).isEqualTo("What is Java?");
        assertThat(saved.getAnswer()).isEqualTo("Java is a programming language.");
        assertThat(saved.getSourceEvidence()).isEqualTo("Java is platform independent.");
        assertThat(saved.getDifficulty()).isEqualTo(FlashcardDifficulty.EASY);
        assertThat(saved.getStatus()).isEqualTo(FlashcardStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldFindFlashcardsByNoteIdAndUserId() {
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "Question 1", "Answer 1", "Evidence 1"
        ));
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "Question 2", "Answer 2", "Evidence 2"
        ));
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 20L, "Other user question", "Answer", "Evidence"
        ));
        flashcardRepository.saveAndFlush(createFlashcard(
                2L, 10L, "Other note question", "Answer", "Evidence"
        ));

        List<Flashcard> results =
                flashcardRepository.findByNoteIdAndUserIdOrderByCreatedAtDesc(1L, 10L);

        assertThat(results).hasSize(2);
        assertThat(results)
                .extracting(Flashcard::getQuestion)
                .containsExactlyInAnyOrder("Question 1", "Question 2");
    }

    @Test
    void shouldReturnEmptyListWhenNoteHasNoFlashcardsForUser() {
        List<Flashcard> results =
                flashcardRepository.findByNoteIdAndUserIdOrderByCreatedAtDesc(999L, 10L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldFindFlashcardsByUserIdAndStatus() {
        Flashcard active = createFlashcard(
                1L, 10L, "Active question", "Answer", "Evidence"
        );
        active.setStatus(FlashcardStatus.ACTIVE);

        Flashcard archived = createFlashcard(
                1L, 10L, "Archived question", "Answer", "Evidence"
        );
        archived.setStatus(FlashcardStatus.ARCHIVED);

        flashcardRepository.saveAndFlush(active);
        flashcardRepository.saveAndFlush(archived);
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 20L, "Other user active", "Answer", "Evidence"
        ));

        List<Flashcard> results =
                flashcardRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                        10L, FlashcardStatus.ACTIVE
                );

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getQuestion()).isEqualTo("Active question");
        assertThat(results.get(0).getStatus()).isEqualTo(FlashcardStatus.ACTIVE);
    }

    @Test
    void shouldFindFlashcardByIdAndUserId() {
        Flashcard saved = flashcardRepository.saveAndFlush(
                createFlashcard(1L, 10L, "Java question", "Answer", "Evidence")
        );

        Optional<Flashcard> result =
                flashcardRepository.findByIdAndUserId(saved.getId(), 10L);

        assertThat(result).isPresent();
        assertThat(result.get().getQuestion()).isEqualTo("Java question");
    }

    @Test
    void shouldNotFindFlashcardWhenUserIdDoesNotMatch() {
        Flashcard saved = flashcardRepository.saveAndFlush(
                createFlashcard(1L, 10L, "Java question", "Answer", "Evidence")
        );

        Optional<Flashcard> result =
                flashcardRepository.findByIdAndUserId(saved.getId(), 20L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldCheckDuplicateQuestionIgnoringCaseAndMatchingEvidence() {
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "What is Java?", "Answer", "Java is platform independent."
        ));

        boolean exists =
                flashcardRepository
                        .existsByNoteIdAndUserIdAndQuestionIgnoreCaseAndSourceEvidence(
                                1L,
                                10L,
                                "WHAT IS JAVA?",
                                "Java is platform independent."
                        );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenDuplicateQuestionEvidenceDoesNotMatch() {
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "What is Java?", "Answer", "Java evidence"
        ));

        boolean exists =
                flashcardRepository
                        .existsByNoteIdAndUserIdAndQuestionIgnoreCaseAndSourceEvidence(
                                1L,
                                10L,
                                "What is Java?",
                                "Different evidence"
                        );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldCheckDuplicateSourceEvidence() {
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "Question", "Answer", "Java evidence"
        ));

        boolean exists =
                flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                        1L, 10L, "Java evidence"
                );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldNotFindSourceEvidenceForDifferentUserOrNote() {
        flashcardRepository.saveAndFlush(createFlashcard(
                1L, 10L, "Question", "Answer", "Java evidence"
        ));

        boolean differentUser =
                flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                        1L, 20L, "Java evidence"
                );

        boolean differentNote =
                flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                        2L, 10L, "Java evidence"
                );

        assertThat(differentUser).isFalse();
        assertThat(differentNote).isFalse();
    }

    private Flashcard createFlashcard(
            Long noteId,
            Long userId,
            String question,
            String answer,
            String sourceEvidence
    ) {
        Flashcard flashcard = new Flashcard();
        flashcard.setNoteId(noteId);
        flashcard.setUserId(userId);
        flashcard.setQuestion(question);
        flashcard.setAnswer(answer);
        flashcard.setSourceEvidence(sourceEvidence);
        flashcard.setDifficulty(FlashcardDifficulty.EASY);
        flashcard.setStatus(FlashcardStatus.ACTIVE);
        return flashcard;
    }
}
