package com.jeevan.smart_notes_api.knowledge.repository;

import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeClaimRepository
        extends JpaRepository<KnowledgeClaim, Long> {

    List<KnowledgeClaim> findByNoteIdAndUserIdOrderByCreatedAtDesc(
            Long noteId,
            Long userId
    );

    List<KnowledgeClaim> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
            Long noteId,
            Long userId,
            String claimText
    );
}