
package com.jeevan.smart_notes_api.learning.revision.service;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.learning.revision.dto.response.RevisionScheduleResponse;
import com.jeevan.smart_notes_api.learning.revision.entity.RevisionSchedule;
import com.jeevan.smart_notes_api.learning.revision.repository.RevisionScheduleRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RevisionScheduleServiceTest {

    @Mock
    private RevisionScheduleRepository scheduleRepository;

    @Mock
    private FlashcardRepository flashcardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RevisionScheduleService revisionScheduleService;

    private User user;
    private Flashcard flashcard;

    private final Long userId = 1L;
    private final Long flashcardId = 10L;
    private final String email = "test@example.com";

    @BeforeEach
    void setUp() {
        user = mock(User.class);
        flashcard = mock(Flashcard.class);

        lenient().when(user.getId()).thenReturn(userId);
        lenient().when(flashcard.getQuestion()).thenReturn("What is Java?");
        lenient().when(flashcard.getAnswer())
                .thenReturn("Java is a programming language.");
        lenient().when(flashcard.getStatus())
                .thenReturn(FlashcardStatus.ACTIVE);

        lenient().when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        lenient().when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));
    }

    // --------------------------------------------------
    // 1. UPDATE AFTER REVIEW TESTS
    // --------------------------------------------------

    @Test
    void updateAfterReview_ShouldCreateInitialSchedule_WhenScheduleDoesNotExist() {

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        when(scheduleRepository.save(any(RevisionSchedule.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        LocalDateTime after = LocalDateTime.now();

        verify(scheduleRepository).save(argThat(schedule ->
                schedule.getFlashcardId().equals(flashcardId)
                        && schedule.getUserId().equals(userId)
                        && schedule.getConsecutiveCorrect() == 1
                        && !schedule.isCompleted()
                        && schedule.getLastReviewedAt() != null
                        && !schedule.getLastReviewedAt().isBefore(before)
                        && !schedule.getLastReviewedAt().isAfter(after)
                        && !schedule.getNextReviewAt().isBefore(before.plusDays(1))
        ));
    }

    @Test
    void updateAfterReview_ShouldSetOneDayInterval_WhenFirstCorrectReview() {

        RevisionSchedule schedule = createSchedule(0);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(1, schedule.getConsecutiveCorrect());
        assertNotNull(schedule.getLastReviewedAt());
        assertFalse(schedule.isCompleted());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(1).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldSetThreeDayInterval_WhenSecondCorrectReview() {

        RevisionSchedule schedule = createSchedule(1);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(2, schedule.getConsecutiveCorrect());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(3).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldSetSevenDayInterval_WhenThirdCorrectReview() {

        RevisionSchedule schedule = createSchedule(2);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(3, schedule.getConsecutiveCorrect());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(7).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldSetFourteenDayInterval_WhenFourthCorrectReview() {

        RevisionSchedule schedule = createSchedule(3);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(4, schedule.getConsecutiveCorrect());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(14).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldSetThirtyDayInterval_WhenFifthCorrectReview() {

        RevisionSchedule schedule = createSchedule(4);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(5, schedule.getConsecutiveCorrect());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(30).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldSetThirtyDayInterval_WhenStreakIsAboveFive() {

        RevisionSchedule schedule = createSchedule(7);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertEquals(8, schedule.getConsecutiveCorrect());
        assertTrue(schedule.getNextReviewAt().isAfter(before.plusDays(30).minusSeconds(1)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldResetStreakAndScheduleTenMinutes_WhenDontKnow() {

        RevisionSchedule schedule = createSchedule(5);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        LocalDateTime before = LocalDateTime.now();

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.DONT_KNOW
        );

        LocalDateTime after = LocalDateTime.now();

        assertEquals(0, schedule.getConsecutiveCorrect());
        assertNotNull(schedule.getLastReviewedAt());
        assertFalse(schedule.isCompleted());

        assertFalse(schedule.getNextReviewAt().isBefore(before.plusMinutes(10)));
        assertFalse(schedule.getNextReviewAt().isAfter(after.plusMinutes(10)));

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateAfterReview_ShouldResetCompletedStatus_WhenReviewSubmitted() {

        RevisionSchedule schedule = createSchedule(2);
        schedule.setCompleted(true);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        revisionScheduleService.updateAfterReview(
                flashcardId, userId, ReviewStatus.KNOW
        );

        assertFalse(schedule.isCompleted());

        verify(scheduleRepository).save(schedule);
    }

    // --------------------------------------------------
    // 2. CREATE OR RESET SCHEDULE TESTS
    // --------------------------------------------------

    @Test
    void createOrResetSchedule_ShouldCreateSchedule_WhenScheduleDoesNotExist() {

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        when(scheduleRepository.save(any(RevisionSchedule.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime before = LocalDateTime.now();

        RevisionScheduleResponse response =
                revisionScheduleService.createOrResetSchedule(flashcardId, email);

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        assertEquals(flashcardId, response.flashcardId());
        assertEquals("What is Java?", response.question());
        assertEquals("Java is a programming language.", response.answer());
        assertEquals(0, response.consecutiveCorrect());
        assertNull(response.lastReviewedAt());
        assertFalse(response.completed());

        assertFalse(response.nextReviewAt().isBefore(before.plusDays(1)));
        assertFalse(response.nextReviewAt().isAfter(after.plusDays(1)));

        verify(scheduleRepository).save(any(RevisionSchedule.class));
    }

    @Test
    void createOrResetSchedule_ShouldResetExistingSchedule() {

        RevisionSchedule schedule = createSchedule(5);
        schedule.setLastReviewedAt(LocalDateTime.now().minusDays(5));
        schedule.setCompleted(true);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        when(scheduleRepository.save(schedule)).thenReturn(schedule);

        RevisionScheduleResponse response =
                revisionScheduleService.createOrResetSchedule(flashcardId, email);

        assertEquals(0, schedule.getConsecutiveCorrect());
        assertNull(schedule.getLastReviewedAt());
        assertFalse(schedule.isCompleted());

        assertNotNull(response);
        assertEquals(0, response.consecutiveCorrect());
        assertNull(response.lastReviewedAt());
        assertFalse(response.completed());

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void createOrResetSchedule_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.createOrResetSchedule(flashcardId, email)
        );

        assertEquals("User not found", exception.getMessage());

        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void createOrResetSchedule_ShouldThrowException_WhenFlashcardNotFound() {

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.createOrResetSchedule(flashcardId, email)
        );

        assertEquals(
                "Flashcard not found or access denied",
                exception.getMessage()
        );

        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void createOrResetSchedule_ShouldThrowException_WhenFlashcardArchived() {

        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ARCHIVED);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.createOrResetSchedule(flashcardId, email)
        );

        assertEquals(
                "Flashcard not found or access denied",
                exception.getMessage()
        );

        verify(scheduleRepository, never()).save(any());
    }

    // --------------------------------------------------
    // 3. GET DUE REVISIONS TESTS
    // --------------------------------------------------

    @Test
    void getDueRevisions_ShouldReturnDueSchedules() {

        RevisionSchedule schedule = createSchedule(2);
        schedule.setNextReviewAt(LocalDateTime.now().minusMinutes(5));

        when(scheduleRepository
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        eq(userId), any(LocalDateTime.class)
                ))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getDueRevisions(email);

        assertEquals(1, responses.size());
        assertEquals(flashcardId, responses.get(0).flashcardId());
        assertEquals("What is Java?", responses.get(0).question());
        assertTrue(responses.get(0).due());
        assertFalse(responses.get(0).completed());
    }

    @Test
    void getDueRevisions_ShouldReturnEmptyList_WhenNoSchedulesExist() {

        when(scheduleRepository
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        eq(userId), any(LocalDateTime.class)
                ))
                .thenReturn(List.of());

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getDueRevisions(email);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getDueRevisions_ShouldExcludeArchivedFlashcards() {

        RevisionSchedule schedule = createSchedule(1);
        schedule.setNextReviewAt(LocalDateTime.now().minusMinutes(5));

        when(scheduleRepository
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        eq(userId), any(LocalDateTime.class)
                ))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ARCHIVED);

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getDueRevisions(email);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getDueRevisions_ShouldExcludeSchedules_WhenFlashcardDoesNotExist() {

        RevisionSchedule schedule = createSchedule(1);

        when(scheduleRepository
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        eq(userId), any(LocalDateTime.class)
                ))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getDueRevisions(email);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getDueRevisions_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.getDueRevisions(email)
        );

        verify(scheduleRepository, never())
                .findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
                        anyLong(), any(LocalDateTime.class)
                );
    }

    // --------------------------------------------------
    // 4. GET ALL SCHEDULES TESTS
    // --------------------------------------------------

    @Test
    void getAllSchedules_ShouldReturnActiveSchedules() {

        RevisionSchedule schedule = createSchedule(3);

        when(scheduleRepository
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(userId))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getAllSchedules(email);

        assertEquals(1, responses.size());
        assertEquals(flashcardId, responses.get(0).flashcardId());
        assertEquals(3, responses.get(0).consecutiveCorrect());
    }

    @Test
    void getAllSchedules_ShouldReturnEmptyList_WhenNoSchedulesExist() {

        when(scheduleRepository
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(userId))
                .thenReturn(List.of());

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getAllSchedules(email);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getAllSchedules_ShouldExcludeArchivedFlashcards() {

        RevisionSchedule schedule = createSchedule(1);

        when(scheduleRepository
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(userId))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ARCHIVED);

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getAllSchedules(email);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getAllSchedules_ShouldExcludeSchedules_WhenFlashcardDoesNotExist() {

        RevisionSchedule schedule = createSchedule(1);

        when(scheduleRepository
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(userId))
                .thenReturn(List.of(schedule));

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        List<RevisionScheduleResponse> responses =
                revisionScheduleService.getAllSchedules(email);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getAllSchedules_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.getAllSchedules(email)
        );

        verify(scheduleRepository, never())
                .findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(anyLong());
    }

    // --------------------------------------------------
    // 5. GET SINGLE SCHEDULE TESTS
    // --------------------------------------------------

    @Test
    void getSchedule_ShouldReturnSchedule_WhenScheduleExists() {

        RevisionSchedule schedule = createSchedule(3);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        RevisionScheduleResponse response =
                revisionScheduleService.getSchedule(flashcardId, email);

        assertNotNull(response);
        assertEquals(flashcardId, response.flashcardId());
        assertEquals("What is Java?", response.question());
        assertEquals("Java is a programming language.", response.answer());
        assertEquals(3, response.consecutiveCorrect());
        assertFalse(response.completed());
    }

    @Test
    void getSchedule_ShouldThrowException_WhenScheduleNotFound() {

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.getSchedule(flashcardId, email)
        );

        assertEquals("Revision schedule not found", exception.getMessage());
    }

    @Test
    void getSchedule_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.getSchedule(flashcardId, email)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void getSchedule_ShouldThrowException_WhenFlashcardArchived() {

        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ARCHIVED);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.getSchedule(flashcardId, email)
        );

        assertEquals(
                "Flashcard not found or access denied",
                exception.getMessage()
        );

        verify(scheduleRepository, never())
                .findByFlashcardIdAndUserId(anyLong(), anyLong());
    }

    // --------------------------------------------------
    // 6. COMPLETE REVISION TESTS
    // --------------------------------------------------

    @Test
    void completeRevision_ShouldMarkScheduleCompleted() {

        RevisionSchedule schedule = createSchedule(3);

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(schedule));

        when(scheduleRepository.save(schedule)).thenReturn(schedule);

        RevisionScheduleResponse response =
                revisionScheduleService.completeRevision(flashcardId, email);

        assertTrue(schedule.isCompleted());

        assertNotNull(response);
        assertTrue(response.completed());
        assertEquals(flashcardId, response.flashcardId());

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void completeRevision_ShouldThrowException_WhenScheduleNotFound() {

        when(scheduleRepository.findByFlashcardIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.completeRevision(flashcardId, email)
        );

        assertEquals("Revision schedule not found", exception.getMessage());

        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void completeRevision_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.completeRevision(flashcardId, email)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void completeRevision_ShouldThrowException_WhenFlashcardArchived() {

        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ARCHIVED);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> revisionScheduleService.completeRevision(flashcardId, email)
        );

        assertEquals(
                "Flashcard not found or access denied",
                exception.getMessage()
        );

        verify(scheduleRepository, never()).save(any());
    }

    // --------------------------------------------------
    // HELPER METHOD
    // --------------------------------------------------

    private RevisionSchedule createSchedule(int consecutiveCorrect) {

        RevisionSchedule schedule = new RevisionSchedule();

        schedule.setFlashcardId(flashcardId);
        schedule.setUserId(userId);
        schedule.setConsecutiveCorrect(consecutiveCorrect);
        schedule.setLastReviewedAt(LocalDateTime.now().minusDays(1));
        schedule.setNextReviewAt(LocalDateTime.now().plusDays(1));
        schedule.setCompleted(false);

        return schedule;
    }
}
