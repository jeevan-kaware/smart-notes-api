
package com.jeevan.smart_notes_api.learning.flashcard.service;

import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.learning.flashcard.dto.request.FlashcardReviewRequest;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardLearningProgressResponse;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardReviewResponse;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardReview;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.entity.ReviewStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardReviewRepository;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.WeakTopicResponse;
import com.jeevan.smart_notes_api.learning.revision.service.RevisionScheduleService;
import java.util.*;
@Service
public class FlashcardReviewService {

    private final FlashcardRepository flashcardRepository;
    private final FlashcardReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final RevisionScheduleService revisionScheduleService;
    public FlashcardReviewService(
            FlashcardRepository flashcardRepository,
            FlashcardReviewRepository reviewRepository,
            UserRepository userRepository,
            NoteRepository noteRepository,
            RevisionScheduleService revisionScheduleService
    ) {
        this.flashcardRepository = flashcardRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
        this.revisionScheduleService = revisionScheduleService;
    }


    @Transactional
    public FlashcardReviewResponse submitReview(
            Long flashcardId,
            String email,
            FlashcardReviewRequest request
    ) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"))
                .getId();

        Flashcard flashcard = flashcardRepository
                .findByIdAndUserId(flashcardId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Flashcard not found or access denied"
                        ));

        if (flashcard.getStatus() != FlashcardStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Archived flashcards cannot be reviewed"
            );
        }

        if (request == null || request.status() == null) {
            throw new IllegalArgumentException(
                    "Review status is required"
            );
        }

        FlashcardReview review = new FlashcardReview();
        review.setFlashcardId(flashcardId);
        review.setUserId(userId);
        review.setStatus(request.status());

        FlashcardReview saved = reviewRepository.save(review);

        // Automatically update spaced repetition schedule
        revisionScheduleService.updateAfterReview(
                flashcardId,
                userId,
                request.status()
        );

        return new FlashcardReviewResponse(
                saved.getId(),
                saved.getFlashcardId(),
                saved.getStatus(),
                saved.getReviewedAt()
        );
    }

    @Transactional(readOnly = true)
    public java.util.List<FlashcardReviewResponse> getReviewHistory(
            Long flashcardId,
            String email
    ) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();

        flashcardRepository.findByIdAndUserId(flashcardId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Flashcard not found or access denied"
                ));

        return reviewRepository
                .findByFlashcardIdAndUserIdOrderByReviewedAtDesc(
                        flashcardId,
                        userId
                )
                .stream()
                .map(review -> new FlashcardReviewResponse(
                        review.getId(),
                        review.getFlashcardId(),
                        review.getStatus(),
                        review.getReviewedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public FlashcardLearningProgressResponse getLearningProgress(String email) {

        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();

        long knowCount = reviewRepository.countByUserIdAndStatus(
                userId,
                ReviewStatus.KNOW
        );

        long dontKnowCount = reviewRepository.countByUserIdAndStatus(
                userId,
                ReviewStatus.DONT_KNOW
        );

        long totalReviews = knowCount + dontKnowCount;

        double accuracy = totalReviews == 0
                ? 0.0
                : Math.round((knowCount * 10000.0) / totalReviews) / 100.0;

        return new FlashcardLearningProgressResponse(
                totalReviews,
                knowCount,
                dontKnowCount,
                accuracy
        );
    }

    @Transactional(readOnly = true)
    public List<WeakTopicResponse> getWeakTopics(String email) {

        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();

        List<Flashcard> flashcards =
                flashcardRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                        userId, FlashcardStatus.ACTIVE
                );

        Map<Long, long[]> topicStats = new HashMap<>();

        for (Flashcard flashcard : flashcards) {

            Long noteId = flashcard.getNoteId();

            long knowCount = reviewRepository.countByFlashcardIdAndUserIdAndStatus(
                    flashcard.getId(), userId, ReviewStatus.KNOW
            );

            long dontKnowCount = reviewRepository.countByFlashcardIdAndUserIdAndStatus(
                    flashcard.getId(), userId, ReviewStatus.DONT_KNOW
            );

            long[] stats = topicStats.computeIfAbsent(noteId, key -> new long[2]);

            stats[0] += knowCount;
            stats[1] += dontKnowCount;
        }

        List<WeakTopicResponse> result = new ArrayList<>();

        for (Map.Entry<Long, long[]> entry : topicStats.entrySet()) {

            Long noteId = entry.getKey();
            long knowCount = entry.getValue()[0];
            long dontKnowCount = entry.getValue()[1];

            long totalReviews = knowCount + dontKnowCount;

            if (totalReviews == 0) {
                continue;
            }

            double weaknessPercentage =
                    Math.round((dontKnowCount * 10000.0) / totalReviews) / 100.0;

            String topic = noteRepository.findByIdAndUserEmail(noteId, email)
                    .orElseThrow(() -> new IllegalArgumentException("Note not found"))
                    .getTitle();

            boolean weak = weaknessPercentage >= 50.0;

            result.add(new WeakTopicResponse(
                    noteId,
                    topic,
                    totalReviews,
                    knowCount,
                    dontKnowCount,
                    weaknessPercentage,
                    weak
            ));
        }

        result.sort(
                Comparator.comparingDouble(WeakTopicResponse::weaknessPercentage)
                        .reversed()
        );

        return result;
    }

}
