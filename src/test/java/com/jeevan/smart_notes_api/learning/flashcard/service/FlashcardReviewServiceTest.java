
package com.jeevan.smart_notes_api.learning.flashcard.service;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.learning.flashcard.dto.request.FlashcardReviewRequest;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardReviewResponse;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardReview;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardReviewRepository;
import com.jeevan.smart_notes_api.learning.revision.service.RevisionScheduleService;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlashcardReviewServiceTest {

    @Mock
    private FlashcardRepository flashcardRepository;

    @Mock
    private FlashcardReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private RevisionScheduleService revisionScheduleService;

    @InjectMocks
    private FlashcardReviewService flashcardReviewService;


    // TEST 1: Successful review submission

    @Test
    void submitReview_ShouldSaveReviewAndUpdateSchedule() {

        Long userId = 1L;
        Long flashcardId = 10L;
        String email = "test@example.com";

        User user = mock(User.class);
        Flashcard flashcard = mock(Flashcard.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));
        when(flashcard.getStatus()).thenReturn(FlashcardStatus.ACTIVE);

        FlashcardReviewRequest request =
                new FlashcardReviewRequest(ReviewStatus.KNOW);

        FlashcardReview savedReview = mock(FlashcardReview.class);

        when(savedReview.getId()).thenReturn(100L);
        when(savedReview.getFlashcardId()).thenReturn(flashcardId);
        when(savedReview.getStatus()).thenReturn(ReviewStatus.KNOW);

        when(reviewRepository.save(any(FlashcardReview.class)))
                .thenReturn(savedReview);

        FlashcardReviewResponse response =
                flashcardReviewService.submitReview(
                        flashcardId, email, request);

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals(flashcardId, response.flashcardId());
        assertEquals(ReviewStatus.KNOW, response.status());

        verify(reviewRepository, times(1))
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, times(1))
                .updateAfterReview(
                        flashcardId, userId, ReviewStatus.KNOW);
    }


    // TEST 2: User does not exist

    @Test
    void submitReview_ShouldThrowException_WhenUserNotFound() {

        String email = "unknown@gmail.com";
        Long flashcardId = 1L;

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flashcardReviewService.submitReview(
                        flashcardId, email, null)
        );

        assertEquals("User not found", exception.getMessage());

        verify(flashcardRepository, never())
                .findByIdAndUserId(anyLong(), anyLong());

        verify(reviewRepository, never())
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, never())
                .updateAfterReview(anyLong(), anyLong(), any());
    }


    // TEST 3: Flashcard does not exist or user does not own it

    @Test
    void submitReview_ShouldThrowException_WhenFlashcardNotFound() {

        String email = "jeevan@gmail.com";
        Long flashcardId = 1L;
        Long userId = 10L;

        User user = mock(User.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flashcardReviewService.submitReview(
                        flashcardId, email, null)
        );

        assertEquals(
                "Flashcard not found or access denied",
                exception.getMessage()
        );

        verify(reviewRepository, never())
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, never())
                .updateAfterReview(anyLong(), anyLong(), any());
    }


    // TEST 4: Archived flashcard cannot be reviewed

    @Test
    void submitReview_ShouldThrowException_WhenFlashcardIsArchived() {

        String email = "jeevan@gmail.com";
        Long flashcardId = 1L;
        Long userId = 10L;

        User user = mock(User.class);
        Flashcard flashcard = mock(Flashcard.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        when(flashcard.getStatus())
                .thenReturn(FlashcardStatus.ARCHIVED);

        FlashcardReviewRequest request =
                new FlashcardReviewRequest(ReviewStatus.KNOW);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flashcardReviewService.submitReview(
                        flashcardId, email, request)
        );

        assertEquals(
                "Archived flashcards cannot be reviewed",
                exception.getMessage()
        );

        verify(reviewRepository, never())
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, never())
                .updateAfterReview(anyLong(), anyLong(), any());
    }


    // TEST 5: Null review request

    @Test
    void submitReview_ShouldThrowException_WhenRequestIsNull() {

        String email = "jeevan@gmail.com";
        Long flashcardId = 1L;
        Long userId = 10L;

        User user = mock(User.class);
        Flashcard flashcard = mock(Flashcard.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        when(flashcard.getStatus())
                .thenReturn(FlashcardStatus.ACTIVE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flashcardReviewService.submitReview(
                        flashcardId, email, null)
        );

        assertEquals(
                "Review status is required",
                exception.getMessage()
        );

        verify(reviewRepository, never())
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, never())
                .updateAfterReview(anyLong(), anyLong(), any());
    }


    // TEST 6: Null review status

    @Test
    void submitReview_ShouldThrowException_WhenReviewStatusIsNull() {

        String email = "jeevan@gmail.com";
        Long flashcardId = 1L;
        Long userId = 10L;

        User user = mock(User.class);
        Flashcard flashcard = mock(Flashcard.class);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(flashcardId, userId))
                .thenReturn(Optional.of(flashcard));

        when(flashcard.getStatus())
                .thenReturn(FlashcardStatus.ACTIVE);

        FlashcardReviewRequest request =
                new FlashcardReviewRequest(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flashcardReviewService.submitReview(
                        flashcardId, email, request)
        );

        assertEquals(
                "Review status is required",
                exception.getMessage()
        );

        verify(reviewRepository, never())
                .save(any(FlashcardReview.class));

        verify(revisionScheduleService, never())
                .updateAfterReview(anyLong(), anyLong(), any());
    }
}