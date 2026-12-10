package com.jeevan.smart_notes_api.knowledge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.jeevan.smart_notes_api.knowledge.dto.request.ConflictReviewRequest;
import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeConflictResponse;

import com.jeevan.smart_notes_api.knowledge.entity.ConflictStatus;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeConflict;

import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeClaimRepository;
import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeConflictRepository;

import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class KnowledgeConflictService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final NoteRepository noteRepository;
    private final KnowledgeClaimRepository claimRepository;
    private final KnowledgeConflictRepository conflictRepository;

    public KnowledgeConflictService(
            ChatClient.Builder chatClientBuilder,
            ObjectMapper objectMapper,
            NoteRepository noteRepository,
            KnowledgeClaimRepository claimRepository,
            KnowledgeConflictRepository conflictRepository
    ) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.noteRepository = noteRepository;
        this.claimRepository = claimRepository;
        this.conflictRepository = conflictRepository;
    }

    @Transactional
    public List<KnowledgeConflictResponse> detectConflicts(
            Long noteId,
            String email
    ) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Note not found")
                );

        Long userId = note.getUser().getId();

        List<KnowledgeClaim> claims =
                claimRepository.findByNoteIdAndUserIdOrderByCreatedAtDesc(
                        noteId,
                        userId
                );

        if (claims.size() < 2) {
            return List.of();
        }

        // Send only claim IDs and claim text to the AI.
        String claimsJson;

        try {
            List<Map<String, Object>> claimInputs = claims.stream()
                    .map(claim -> Map.<String, Object>of(
                            "id", claim.getId(),
                            "claimText", claim.getClaimText()
                    ))
                    .toList();

            claimsJson = objectMapper.writeValueAsString(claimInputs);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not prepare claims for comparison",
                    exception
            );
        }

        String prompt = """
                You are a cautious knowledge consistency analysis engine.

                Analyze the supplied claims and identify only pairs that
                may express genuinely conflicting information.

                Important rules:
                1. Compare claims only from the supplied input.
                2. Do not use external knowledge.
                3. Do not invent facts.
                4. Do not treat related technologies or complementary
                   statements as contradictions.
                5. Different dates, contexts, versions or conditions may
                   explain apparent differences. Do not call them definite
                   contradictions without sufficient evidence.
                6. Return only claim IDs that exist in the input.
                7. Do not compare a claim with itself.
                8. If there is no meaningful conflict, return an empty array.
                9. These are possible conflicts, not verified false facts.

                Conflict types may include:
                - DIRECT_CONTRADICTION
                - VALUE_MISMATCH
                - DATE_MISMATCH
                - STATUS_MISMATCH
                - CONTEXT_MISMATCH
                - OTHER

                Return ONLY valid JSON in this format:

                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "Explain why these claims may conflict."
                    }
                  ]
                }

                If no conflicts exist:
                {"conflicts":[]}

                CLAIMS:
                %s
                """.formatted(claimsJson);

        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        if (aiResponse == null || aiResponse.isBlank()) {
            throw new IllegalStateException(
                    "AI returned an empty conflict analysis"
            );
        }

        try {
            JsonNode root = objectMapper.readTree(aiResponse);
            JsonNode conflictArray = root.path("conflicts");

            if (!conflictArray.isArray()) {
                throw new IllegalStateException(
                        "Invalid AI response: conflicts array missing"
                );
            }

            Map<Long, KnowledgeClaim> claimMap = claims.stream()
                    .collect(Collectors.toMap(
                            KnowledgeClaim::getId,
                            Function.identity()
                    ));

            List<KnowledgeConflictResponse> results = new ArrayList<>();

            for (JsonNode item : conflictArray) {

                long claimAId = item.path("claimAId").asLong(-1);
                long claimBId = item.path("claimBId").asLong(-1);

                if (claimAId <= 0 || claimBId <= 0
                        || claimAId == claimBId) {
                    continue;
                }

                KnowledgeClaim claimA = claimMap.get(claimAId);
                KnowledgeClaim claimB = claimMap.get(claimBId);

                // Never trust IDs returned by the AI without checking
                // that both claims belong to this user's requested note.
                if (claimA == null || claimB == null) {
                    continue;
                }

                // Store each pair in a consistent order.
                if (claimAId > claimBId) {
                    KnowledgeClaim temp = claimA;
                    claimA = claimB;
                    claimB = temp;
                }

                if (conflictRepository.existsByUserIdAndClaimAIdAndClaimBId(
                        userId,
                        claimA.getId(),
                        claimB.getId()
                )) {
                    continue;
                }

                String conflictType =
                        item.path("conflictType").asText("OTHER").trim();

                String explanation =
                        item.path("explanation").asText("").trim();

                if (explanation.isBlank()) {
                    continue;
                }

                if (conflictType.isBlank() || conflictType.length() > 100) {
                    conflictType = "OTHER";
                }

                KnowledgeConflict conflict = new KnowledgeConflict();

                conflict.setNoteId(noteId);
                conflict.setUserId(userId);

                conflict.setClaimAId(claimA.getId());
                conflict.setClaimBId(claimB.getId());

                conflict.setClaimAText(claimA.getClaimText());
                conflict.setClaimBText(claimB.getClaimText());

                // Evidence is taken from the saved claims,
                // not generated or rewritten by the AI.
                conflict.setEvidenceA(claimA.getSourceText());
                conflict.setEvidenceB(claimB.getSourceText());

                conflict.setConflictType(conflictType);
                conflict.setExplanation(explanation);
                conflict.setStatus(ConflictStatus.PENDING);

                KnowledgeConflict saved =
                        conflictRepository.save(conflict);

                results.add(toResponse(saved));
            }

            return results;

        } catch (Exception exception) {

        System.err.println(
                "Knowledge Conflict Detection Error: "
                        + exception.getMessage()
        );

        exception.printStackTrace();

        throw new IllegalStateException(
                "Conflict detection failed: " + exception.getMessage(),
                exception
        );
    }
    }

    @Transactional(readOnly = true)
    public List<KnowledgeConflictResponse> getConflicts(
            Long noteId,
            String email
    ) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Note not found")
                );

        return conflictRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                        noteId,
                        note.getUser().getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public KnowledgeConflictResponse reviewConflict(
            Long noteId,
            Long conflictId,
            ConflictReviewRequest request,
            String email
    ) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Note not found")
                );

        if (request.status() == ConflictStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Review status must be CONFIRMED, DISMISSED or RESOLVED"
            );
        }

        KnowledgeConflict conflict = conflictRepository
                .findByIdAndNoteIdAndUserId(
                        conflictId,
                        noteId,
                        note.getUser().getId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Conflict not found")
                );

        conflict.setStatus(request.status());
        conflict.setReviewNote(request.reviewNote());
        conflict.setReviewedAt(LocalDateTime.now());

        return toResponse(conflictRepository.save(conflict));
    }

    private KnowledgeConflictResponse toResponse(
            KnowledgeConflict conflict
    ) {
        return new KnowledgeConflictResponse(
                conflict.getId(),
                conflict.getNoteId(),
                conflict.getClaimAId(),
                conflict.getClaimBId(),
                conflict.getClaimAText(),
                conflict.getClaimBText(),
                conflict.getEvidenceA(),
                conflict.getEvidenceB(),
                conflict.getConflictType(),
                conflict.getExplanation(),
                conflict.getStatus(),
                conflict.getReviewNote(),
                conflict.getCreatedAt(),
                conflict.getReviewedAt()
        );
    }
}