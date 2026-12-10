
package com.jeevan.smart_notes_api.learning.flashcard.repository;

import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardReview;
import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FlashcardReviewRepositoryTest {

    @Autowired
    private FlashcardReviewRepository flashcardReviewRepository;

    @Test
    void shouldSaveFlashcardReviewSuccessfully() {
        FlashcardReview review = createReview(100L, 10L, ReviewStatus.KNOW);

        FlashcardReview saved = flashcardReviewRepository.saveAndFlush(review);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFlashcardId()).isEqualTo(100L);
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getStatus()).isEqualTo(ReviewStatus.KNOW);
        assertThat(saved.getReviewedAt()).isNotNull();
    }

    @Test
    void shouldFindReviewsByFlashcardIdAndUserId() {
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.DONT_KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 20L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(200L, 10L, ReviewStatus.KNOW)
        );

        List<FlashcardReview> results =
                flashcardReviewRepository
                        .findByFlashcardIdAndUserIdOrderByReviewedAtDesc(100L, 10L);

        assertThat(results).hasSize(2);
        assertThat(results)
                .extracting(FlashcardReview::getStatus)
                .containsExactlyInAnyOrder(ReviewStatus.KNOW, ReviewStatus.DONT_KNOW);
    }

    @Test
    void shouldReturnEmptyListWhenFlashcardHasNoReviewsForUser() {
        List<FlashcardReview> results =
                flashcardReviewRepository
                        .findByFlashcardIdAndUserIdOrderByReviewedAtDesc(999L, 10L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldFindAllReviewsByUserId() {
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(200L, 10L, ReviewStatus.DONT_KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(300L, 20L, ReviewStatus.KNOW)
        );

        List<FlashcardReview> results =
                flashcardReviewRepository.findByUserIdOrderByReviewedAtDesc(10L);

        assertThat(results).hasSize(2);
        assertThat(results)
                .allMatch(review -> review.getUserId().equals(10L));
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoReviews() {
        List<FlashcardReview> results =
                flashcardReviewRepository.findByUserIdOrderByReviewedAtDesc(999L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldCountReviewsByUserIdAndStatus() {
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(200L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(300L, 10L, ReviewStatus.DONT_KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(400L, 20L, ReviewStatus.KNOW)
        );

        long knowCount =
                flashcardReviewRepository.countByUserIdAndStatus(
                        10L, ReviewStatus.KNOW
                );

        long dontKnowCount =
                flashcardReviewRepository.countByUserIdAndStatus(
                        10L, ReviewStatus.DONT_KNOW
                );

        assertThat(knowCount).isEqualTo(2);
        assertThat(dontKnowCount).isEqualTo(1);
    }

    @Test
    void shouldReturnZeroWhenUserHasNoReviewsForStatus() {
        long count =
                flashcardReviewRepository.countByUserIdAndStatus(
                        999L, ReviewStatus.KNOW
                );

        assertThat(count).isZero();
    }

    @Test
    void shouldCountReviewsByFlashcardIdUserIdAndStatus() {
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.DONT_KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 20L, ReviewStatus.KNOW)
        );
        flashcardReviewRepository.saveAndFlush(
                createReview(200L, 10L, ReviewStatus.KNOW)
        );

        long knowCount =
                flashcardReviewRepository.countByFlashcardIdAndUserIdAndStatus(
                        100L, 10L, ReviewStatus.KNOW
                );

        long dontKnowCount =
                flashcardReviewRepository.countByFlashcardIdAndUserIdAndStatus(
                        100L, 10L, ReviewStatus.DONT_KNOW
                );

        assertThat(knowCount).isEqualTo(2);
        assertThat(dontKnowCount).isEqualTo(1);
    }

    @Test
    void shouldReturnZeroWhenFlashcardOrUserDoesNotMatch() {
        flashcardReviewRepository.saveAndFlush(
                createReview(100L, 10L, ReviewStatus.KNOW)
        );

        long differentFlashcard =
                flashcardReviewRepository.countByFlashcardIdAndUserIdAndStatus(
                        200L, 10L, ReviewStatus.KNOW
                );

        long differentUser =
                flashcardReviewRepository.countByFlashcardIdAndUserIdAndStatus(
                        100L, 20L, ReviewStatus.KNOW
                );

        assertThat(differentFlashcard).isZero();
        assertThat(differentUser).isZero();
    }

    private FlashcardReview createReview(
            Long flashcardId,
            Long userId,
            ReviewStatus status
    ) {
        FlashcardReview review = new FlashcardReview();
        review.setFlashcardId(flashcardId);
        review.setUserId(userId);
        review.setStatus(status);
        return review;
    }
}
