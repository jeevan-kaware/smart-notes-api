
package com.jeevan.smart_notes_api.learning.revision.repository;

import com.jeevan.smart_notes_api.learning.revision.entity.RevisionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RevisionScheduleRepository
        extends JpaRepository<RevisionSchedule, Long> {

    Optional<RevisionSchedule> findByFlashcardIdAndUserId(
            Long flashcardId,
            Long userId
    );

    List<RevisionSchedule>
    findByUserIdAndNextReviewAtLessThanEqualAndCompletedFalseOrderByNextReviewAtAsc(
            Long userId,
            LocalDateTime now
    );

    List<RevisionSchedule>
    findByUserIdAndCompletedFalseOrderByNextReviewAtAsc(
            Long userId
    );
}
