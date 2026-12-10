
package com.jeevan.smart_notes_api.learning.revision.service;

import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.learning.revision.dto.response.RevisionScheduleResponse;
import com.jeevan.smart_notes_api.learning.revision.entity.RevisionSchedule;
import com.jeevan.smart_notes_api.learning.revision.repository.RevisionScheduleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RevisionScheduleService {

    private final RevisionScheduleRepository scheduleRepository;
    private final FlashcardRepository flashcardRepository;
    private final UserRepository userRepository;

    public RevisionScheduleService(
            RevisionScheduleRepository scheduleRepository,
            FlashcardRepository flashcardRepository,
            UserRepository userRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.flashcardRepository = flashcardRepository;
        this.userRepository = userRepository;
    }

    // Get logged-in user's ID
    private Long getUserId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"))
                .getId();
    }

    // Validate flashcard ownership and status
    private Flashcard getOwnedFlashcard(Long flashcardId, Long userId) {
        return flashcardRepository.findByIdAndUserId(flashcardId, userId)
                .filter(card -> card.getStatus() == FlashcardStatus.ACTIVE)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Flashcard not found or access denied"
                        ));
    }

    // Convert entity into response DTO
    private RevisionScheduleResponse toResponse(
            RevisionSchedule schedule,
            Flashcard flashcard
    ) {
        return new RevisionScheduleResponse(
                schedule.getId(),
                schedule.getFlashcardId(),
                flashcard.getQuestion(),
                flashcard.getAnswer(),
                schedule.getConsecutiveCorrect(),
                schedule.getLastReviewedAt(),
                schedule.getNextReviewAt(),
                !schedule.isCompleted()
                        && !schedule.getNextReviewAt().isAfter(LocalDateTime.now()),
                schedule.isCompleted()
        );
    }

    // Create initial schedule
    private RevisionSchedule createSchedule(Long flashcardId, Long userId) {
        RevisionSchedule schedule = new RevisionSchedule();

        schedule.setFlashcardId(flashcardId);
        schedule.setUserId(userId);
        schedule.setConsecutiveCorrect(0);
        schedule.setNextReviewAt(LocalDateTime.now().plusDays(1));
        schedule.setCompleted(false);

        return schedule;
    }

    // Automatically update schedule after every review
    @Transactional
    public void updateAfterReview(
            Long flashcardId,
            Long userId,
            ReviewStatus status
    ) {

        RevisionSchedule schedule = scheduleRepository
                .findByFlashcardIdAndUserId(flashcardId, userId)
                .orElseGet(() -> createSchedule(flashcardId, userId));

        LocalDateTime now = LocalDateTime.now();

        schedule.setLastReviewedAt(now);
        schedule.setCompleted(false);

        if (status == ReviewStatus.DONT_KNOW) {

            schedule.setConsecutiveCorrect(0);
            schedule.setNextReviewAt(now.plusMinutes(10));

        } else {

            int streak = schedule.getConsecutiveCorrect() + 1;
            schedule.setConsecutiveCorrect(streak);

            int intervalDays = switch (streak) {
                case 1 -> 1;
                case 2 -> 3;
                case 3 -> 7;
                case 4 -> 14;
                default -> 30;
            };

            schedule.setNextReviewAt(now.plusDays(intervalDays));
        }

        scheduleRepository.save(schedule);
    }

    // Manually create or reset schedule
    @Transactional
    public RevisionScheduleResponse createOrResetSchedule(
            Long flashcardId,
            String email
    ) {

        Long userId = getUserId(email);
        Flashcard flashcard = getOwnedFlashcard(flashcardId, userId);

        RevisionSchedule schedule = scheduleRepository
                .findByFlashcardIdAndUserId(flashcardId, userId)
                .orElseGet(() -> createSchedule(flashcardId, userId));

        schedule.setConsecutiveCorrect(0);
        schedule.setLastReviewedAt(null);
        schedule.setNextReviewAt(LocalDateTime.now().plusDays(1));
        schedule.setCompleted(false);

        RevisionSchedule saved = scheduleRepository.save(schedule);

        return toResponse(saved, flashcard);
    }

    // Get all due revisions
    @Transactional(readOnly = true)
    public List<RevisionScheduleResponse> getDueRevisions(String email) {

        Long userId = getUserId(email);

        return scheduleRepository
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        userId,
                        LocalDateTime.now()
                )
                .stream()
                .map(schedule -> {

                    Flashcard card = flashcardRepository
                            .findByIdAndUserId(
                                    schedule.getFlashcardId(),
                                    userId
                            )
                            .orElse(null);

                    if (card == null
                            || card.getStatus() != FlashcardStatus.ACTIVE) {
                        return null;
                    }

                    return toResponse(schedule, card);
                })
                .filter(response -> response != null)
                .toList();
    }

    // Get all active revision schedules
    @Transactional(readOnly = true)
    public List<RevisionScheduleResponse> getAllSchedules(String email) {

        Long userId = getUserId(email);

        return scheduleRepository
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(userId)
                .stream()
                .map(schedule -> {

                    Flashcard card = flashcardRepository
                            .findByIdAndUserId(
                                    schedule.getFlashcardId(),
                                    userId
                            )
                            .orElse(null);

                    if (card == null
                            || card.getStatus() != FlashcardStatus.ACTIVE) {
                        return null;
                    }

                    return toResponse(schedule, card);
                })
                .filter(response -> response != null)
                .toList();
    }

    // Get one flashcard's revision schedule
    @Transactional(readOnly = true)
    public RevisionScheduleResponse getSchedule(
            Long flashcardId,
            String email
    ) {

        Long userId = getUserId(email);
        Flashcard flashcard = getOwnedFlashcard(flashcardId, userId);

        RevisionSchedule schedule = scheduleRepository
                .findByFlashcardIdAndUserId(flashcardId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Revision schedule not found"
                        ));

        return toResponse(schedule, flashcard);
    }

    // Mark revision as completed
    @Transactional
    public RevisionScheduleResponse completeRevision(
            Long flashcardId,
            String email
    ) {

        Long userId = getUserId(email);
        Flashcard flashcard = getOwnedFlashcard(flashcardId, userId);

        RevisionSchedule schedule = scheduleRepository
                .findByFlashcardIdAndUserId(flashcardId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Revision schedule not found"
                        ));

        schedule.setCompleted(true);

        RevisionSchedule saved = scheduleRepository.save(schedule);

        return toResponse(saved, flashcard);
    }
}
