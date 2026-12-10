
package com.jeevan.smart_notes_api.learning.revision.repository;

import com.jeevan.smart_notes_api.learning.revision.entity.RevisionSchedule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RevisionScheduleRepositoryTest {

    @Autowired
    private RevisionScheduleRepository revisionScheduleRepository;

    @Test
    void shouldSaveRevisionScheduleSuccessfully() {
        RevisionSchedule schedule = createSchedule(
                100L, 10L, LocalDateTime.now().plusDays(1)
        );

        RevisionSchedule saved =
                revisionScheduleRepository.saveAndFlush(schedule);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFlashcardId()).isEqualTo(100L);
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getConsecutiveCorrect()).isZero();
        assertThat(saved.getNextReviewAt()).isNotNull();
        assertThat(saved.getLastReviewedAt()).isNull();
        assertThat(saved.isCompleted()).isFalse();
    }

    @Test
    void shouldSetDefaultNextReviewAtWhenValueIsNull() {
        RevisionSchedule schedule = createSchedule(101L, 10L, null);

        LocalDateTime beforeSave = LocalDateTime.now();

        RevisionSchedule saved =
                revisionScheduleRepository.saveAndFlush(schedule);

        LocalDateTime afterSave = LocalDateTime.now();

        assertThat(saved.getNextReviewAt()).isNotNull();
        assertThat(saved.getNextReviewAt())
                .isBetween(beforeSave.plusDays(1), afterSave.plusDays(1));
    }

    @Test
    void shouldFindScheduleByFlashcardIdAndUserId() {
        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 10L, LocalDateTime.now().plusDays(1))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(200L, 10L, LocalDateTime.now().plusDays(2))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 20L, LocalDateTime.now().plusDays(3))
        );

        Optional<RevisionSchedule> result =
                revisionScheduleRepository.findByFlashcardIdAndUserId(
                        100L, 10L
                );

        assertThat(result).isPresent();
        assertThat(result.get().getFlashcardId()).isEqualTo(100L);
        assertThat(result.get().getUserId()).isEqualTo(10L);
    }

    @Test
    void shouldReturnEmptyWhenFlashcardDoesNotBelongToUser() {
        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 10L, LocalDateTime.now().plusDays(1))
        );

        Optional<RevisionSchedule> result =
                revisionScheduleRepository.findByFlashcardIdAndUserId(
                        100L, 20L
                );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindDueIncompleteSchedulesForUser() {
        LocalDateTime now = LocalDateTime.now();

        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 10L, now.minusHours(2))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(200L, 10L, now)
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(300L, 10L, now.plusDays(2))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(400L, 20L, now.minusHours(1))
        );

        RevisionSchedule completed = createSchedule(
                500L, 10L, now.minusHours(3)
        );
        completed.setCompleted(true);
        revisionScheduleRepository.saveAndFlush(completed);

        List<RevisionSchedule> results =
                revisionScheduleRepository
                        .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                                10L, now
                        );

        assertThat(results).hasSize(2);
        assertThat(results)
                .extracting(RevisionSchedule::getFlashcardId)
                .containsExactly(100L, 200L);

        assertThat(results)
                .allMatch(schedule -> !schedule.isCompleted());
    }

    @Test
    void shouldReturnEmptyWhenNoDueIncompleteSchedulesExist() {
        List<RevisionSchedule> results =
                revisionScheduleRepository
                        .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                                10L, LocalDateTime.now()
                        );

        assertThat(results).isEmpty();
    }

    @Test
    void shouldFindAllIncompleteSchedulesForUserInAscendingOrder() {
        LocalDateTime now = LocalDateTime.now();

        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 10L, now.plusDays(3))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(200L, 10L, now.plusDays(1))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(300L, 10L, now.plusDays(2))
        );

        revisionScheduleRepository.saveAndFlush(
                createSchedule(400L, 20L, now.plusDays(1))
        );

        RevisionSchedule completed = createSchedule(
                500L, 10L, now.plusDays(1)
        );
        completed.setCompleted(true);
        revisionScheduleRepository.saveAndFlush(completed);

        List<RevisionSchedule> results =
                revisionScheduleRepository
                        .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(10L);

        assertThat(results).hasSize(3);
        assertThat(results)
                .extracting(RevisionSchedule::getFlashcardId)
                .containsExactly(200L, 300L, 100L);

        assertThat(results)
                .allMatch(schedule -> !schedule.isCompleted());
    }

    @Test
    void shouldReturnEmptyWhenUserHasNoIncompleteSchedules() {
        List<RevisionSchedule> results =
                revisionScheduleRepository
                        .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(999L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldEnforceUniqueFlashcardAndUserCombination() {
        revisionScheduleRepository.saveAndFlush(
                createSchedule(100L, 10L, LocalDateTime.now().plusDays(1))
        );

        assertThatThrownBy(() ->
                revisionScheduleRepository.saveAndFlush(
                        createSchedule(
                                100L, 10L, LocalDateTime.now().plusDays(2)
                        )
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    private RevisionSchedule createSchedule(
            Long flashcardId,
            Long userId,
            LocalDateTime nextReviewAt
    ) {
        RevisionSchedule schedule = new RevisionSchedule();
        schedule.setFlashcardId(flashcardId);
        schedule.setUserId(userId);
        schedule.setNextReviewAt(nextReviewAt);
        return schedule;
    }
}
