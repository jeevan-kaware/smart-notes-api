
package com.jeevan.smart_notes_api.action.repository;

import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.entity.KnowledgeAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgeActionRepository
        extends JpaRepository<KnowledgeAction, Long> {

    List<KnowledgeAction> findByNoteIdAndUserIdOrderByCreatedAtDesc(
            Long noteId, Long userId);

    List<KnowledgeAction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<KnowledgeAction> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId, ActionStatus status);

    Optional<KnowledgeAction> findByIdAndUserId(Long id, Long userId);

    boolean existsByNoteIdAndUserIdAndActionTypeAndTitleAndSourceEvidence(
            Long noteId,
            Long userId,
            com.jeevan.smart_notes_api.action.entity.ActionType actionType,
            String title,
            String sourceEvidence
    );
}
