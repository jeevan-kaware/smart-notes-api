package com.jeevan.smart_notes_api.knowledge.repository;

import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeConflict;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgeConflictRepository
        extends JpaRepository<KnowledgeConflict, Long> {

    List<KnowledgeConflict> findByNoteIdAndUserIdOrderByCreatedAtDesc(
            Long noteId,
            Long userId
    );

    Optional<KnowledgeConflict> findByIdAndNoteIdAndUserId(
            Long id,
            Long noteId,
            Long userId
    );

    boolean existsByUserIdAndClaimAIdAndClaimBId(
            Long userId,
            Long claimAId,
            Long claimBId
    );
}