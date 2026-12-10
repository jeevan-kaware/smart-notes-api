
package com.jeevan.smart_notes_api.knowledge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;

import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeClaimResponse;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;
import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeClaimRepository;

import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeClaimService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final NoteRepository noteRepository;
    private final KnowledgeClaimRepository claimRepository;
    private final UserRepository userRepository;

    public KnowledgeClaimService(
            ChatClient.Builder chatClientBuilder,
            ObjectMapper objectMapper,
            NoteRepository noteRepository,
            KnowledgeClaimRepository claimRepository,
            UserRepository userRepository
    ) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.noteRepository = noteRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<KnowledgeClaimResponse> extractClaims(
            Long noteId,
            String email
    ) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Note not found")
                );

        Long userId = note.getUser().getId();

        String prompt = """
                You are a knowledge extraction engine.

                Extract meaningful factual claims from the supplied note.

                Rules:
                1. Extract only claims explicitly supported by the note.
                2. Do not invent facts or add external knowledge.
                3. Keep each claim atomic and independently understandable.
                4. Preserve the original meaning.
                5. sourceText must be an exact quotation copied from the note.
                6. Confidence must be between 0 and 1.
                7. Use a short category such as TECHNOLOGY, CONCEPT,
                   PROCESS, BUSINESS, PERSONAL or OTHER.
                8. Ignore greetings, filler and meaningless statements.

                Return ONLY valid JSON in this format:

                {
                  "claims": [
                    {
                      "claimText": "A meaningful factual statement",
                      "sourceText": "Exact text from the note",
                      "category": "TECHNOLOGY",
                      "confidence": 0.95
                    }
                  ]
                }

                If no claims exist, return:
                {"claims":[]}

                NOTE TITLE:
                %s

                NOTE CONTENT:
                %s
                """.formatted(note.getTitle(), note.getContent());

        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "AI returned an empty response"
            );
        }

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode claims = root.path("claims");

            if (!claims.isArray()) {
                throw new IllegalStateException(
                        "Invalid AI response: claims array missing"
                );
            }

            List<KnowledgeClaimResponse> savedClaims = new ArrayList<>();

            for (JsonNode item : claims) {

                String claimText = item.path("claimText").asText("").trim();
                String sourceText = item.path("sourceText").asText("").trim();
                String category = item.path("category").asText("OTHER").trim();

                if (claimText.isBlank() || sourceText.isBlank()) {
                    continue;
                }

                if (!note.getContent().contains(sourceText)) {
                    continue;
                }

                if (claimRepository
                        .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                                noteId, userId, claimText
                        )) {
                    continue;
                }

                double score = item.path("confidence").asDouble(0.5);

                if (!Double.isFinite(score)) {
                    score = 0.5;
                }

                score = Math.max(0.0, Math.min(1.0, score));

                KnowledgeClaim claim = new KnowledgeClaim();
                claim.setNoteId(noteId);
                claim.setUserId(userId);
                claim.setClaimText(claimText);
                claim.setSourceText(sourceText);
                claim.setCategory(category.length() > 100
                        ? category.substring(0, 100)
                        : category);
                claim.setConfidence(BigDecimal.valueOf(score));

                KnowledgeClaim saved = claimRepository.save(claim);

                savedClaims.add(toResponse(saved));
            }

            return savedClaims;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to process AI claim extraction response",
                    exception
            );
        }
    }

    @Transactional(readOnly = true)
    public List<KnowledgeClaimResponse> getNoteClaims(
            Long noteId,
            String email
    ) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Note not found")
                );

        return claimRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                        noteId,
                        note.getUser().getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KnowledgeClaimResponse> getAllUserClaims(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return claimRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private KnowledgeClaimResponse toResponse(KnowledgeClaim claim) {
        return new KnowledgeClaimResponse(
                claim.getId(),
                claim.getNoteId(),
                claim.getClaimText(),
                claim.getSourceText(),
                claim.getCategory(),
                claim.getConfidence(),
                claim.getCreatedAt()
        );
    }
}
