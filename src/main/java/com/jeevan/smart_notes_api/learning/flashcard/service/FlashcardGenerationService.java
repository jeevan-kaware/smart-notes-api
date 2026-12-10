
package com.jeevan.smart_notes_api.learning.flashcard.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeevan.smart_notes_api.learning.flashcard.dto.request.FlashcardGenerationRequest;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardGenerationResponse;
import com.jeevan.smart_notes_api.learning.flashcard.dto.response.FlashcardResponse;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardDifficulty;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class FlashcardGenerationService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final NoteRepository noteRepository;
    private final FlashcardRepository flashcardRepository;
    private final UserRepository userRepository;
    public FlashcardGenerationService(
            ChatClient.Builder chatClientBuilder,
            ObjectMapper objectMapper,
            NoteRepository noteRepository,
            FlashcardRepository flashcardRepository,
            UserRepository userRepository
    ) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.noteRepository = noteRepository;
        this.flashcardRepository = flashcardRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FlashcardGenerationResponse generateFlashcards(
            Long noteId,
            String email,
            FlashcardGenerationRequest request
    ) {
        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Note not found or access denied"
                ));

        String noteContent = note.getContent();

        if (noteContent == null || noteContent.isBlank()) {
            throw new IllegalArgumentException("Note content is empty");
        }

        int count = request == null || request.count() == null
                ? 10 : request.count();

        FlashcardDifficulty difficulty =
                request == null || request.difficulty() == null
                        ? FlashcardDifficulty.MEDIUM
                        : request.difficulty();

        String prompt = buildPrompt(
                note.getTitle(),
                noteContent,
                count,
                difficulty
        );

        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        List<Flashcard> generatedCards = parseAndValidateCards(
                aiResponse,
                note,
                count,
                difficulty
        );

        List<Flashcard> savedCards = flashcardRepository.saveAll(generatedCards);

        List<FlashcardResponse> responses = savedCards.stream()
                .map(this::toResponse)
                .toList();

        return new FlashcardGenerationResponse(
                noteId,
                count,
                responses.size(),
                responses
        );
    }

    private String buildPrompt(
            String title,
            String content,
            int count,
            FlashcardDifficulty difficulty
    ) {
        return """
                You are an expert learning assistant.

                Generate flashcards using ONLY the supplied note.

                NOTE TITLE:
                """ + title + """

                NOTE CONTENT:
                """ + content + """

                REQUIREMENTS:
                1. Generate at most %d useful flashcards.
                2. Each question must test one clear concept.
                3. Each answer must be accurate and understandable.
                4. sourceEvidence must be an exact, continuous quotation
                   copied from the note content.
                5. Never invent facts or use outside knowledge.
                6. Avoid repetitive questions.
                7. Difficulty for all cards must be %s.
                8. Return valid JSON only. No Markdown or code fences.

                REQUIRED JSON FORMAT:
                {
                  "flashcards": [
                    {
                      "question": "Question here",
                      "answer": "Answer here",
                      "sourceEvidence": "Exact quotation from the note",
                      "difficulty": "%s"
                    }
                  ]
                }
                """.formatted(count, difficulty.name(), difficulty.name());
    }

    private List<Flashcard> parseAndValidateCards(
            String aiResponse,
            Note note,
            int requestedCount,
            FlashcardDifficulty defaultDifficulty
    ) {
        if (aiResponse == null || aiResponse.isBlank()) {
            throw new IllegalStateException("AI returned an empty response");
        }

        try {
            String json = extractJson(aiResponse);
            JsonNode root = objectMapper.readTree(json);
            JsonNode cardsNode = root.path("flashcards");

            if (!cardsNode.isArray()) {
                throw new IllegalStateException(
                        "AI response does not contain a flashcards array"
                );
            }

            List<Flashcard> cards = new ArrayList<>();
            Long userId = note.getUser().getId();

            for (JsonNode cardNode : cardsNode) {
                if (cards.size() >= requestedCount) {
                    break;
                }

                String question = text(cardNode, "question");
                String answer = text(cardNode, "answer");
                String evidence = text(cardNode, "sourceEvidence");

                if (question.isBlank()
                        || answer.isBlank()
                        || evidence.isBlank()) {
                    continue;
                }

                // Evidence must exist exactly in the original note.
                if (!note.getContent().contains(evidence)) {
                    continue;
                }

                FlashcardDifficulty cardDifficulty =
                        parseDifficulty(
                                text(cardNode, "difficulty"),
                                defaultDifficulty
                        );

                boolean duplicate =
                        flashcardRepository
                                .existsByNoteIdAndUserIdAndSourceEvidence(
                                        note.getId(),
                                        userId,
                                        evidence
                                );

                if (duplicate) {
                    continue;
                }

                Flashcard flashcard = new Flashcard();
                flashcard.setNoteId(note.getId());
                flashcard.setUserId(userId);
                flashcard.setQuestion(question);
                flashcard.setAnswer(answer);
                flashcard.setSourceEvidence(evidence);
                flashcard.setDifficulty(cardDifficulty);

                cards.add(flashcard);
            }

            return cards;

        } catch (IllegalStateException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to process AI flashcard response",
                    exception
            );
        }
    }

    private String extractJson(String response) {
        String cleaned = response.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }

        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');

        if (start < 0 || end <= start) {
            throw new IllegalStateException("No valid JSON found in AI response");
        }

        return cleaned.substring(start, end + 1);
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isTextual() ? value.asText().trim() : "";
    }

    private FlashcardDifficulty parseDifficulty(
            String value,
            FlashcardDifficulty fallback
    ) {
        try {
            return FlashcardDifficulty.valueOf(
                    value.trim().toUpperCase(Locale.ROOT)
            );
        } catch (Exception exception) {
            return fallback;
        }
    }

    private FlashcardResponse toResponse(Flashcard flashcard) {
        return new FlashcardResponse(
                flashcard.getId(),
                flashcard.getNoteId(),
                flashcard.getQuestion(),
                flashcard.getAnswer(),
                flashcard.getSourceEvidence(),
                flashcard.getDifficulty(),
                flashcard.getStatus(),
                flashcard.getCreatedAt(),
                flashcard.getUpdatedAt()
        );
    }
    @Transactional(readOnly = true)
    public List<FlashcardResponse> getFlashcardsByNote(
            Long noteId,
            String email
    ) {
        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Note not found or access denied"
                ));

        return flashcardRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                        note.getId(),
                        note.getUser().getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional
    public FlashcardResponse archiveFlashcard(Long flashcardId, String email) {
        Flashcard flashcard = getOwnedFlashcard(flashcardId, email);

        flashcard.setStatus(FlashcardStatus.ARCHIVED);

        return toResponse(flashcardRepository.save(flashcard));
    }

    @Transactional
    public FlashcardResponse restoreFlashcard(Long flashcardId, String email) {
        Flashcard flashcard = getOwnedFlashcard(flashcardId, email);

        flashcard.setStatus(FlashcardStatus.ACTIVE);

        return toResponse(flashcardRepository.save(flashcard));
    }

    @Transactional
    public void deleteFlashcard(Long flashcardId, String email) {
        Flashcard flashcard = getOwnedFlashcard(flashcardId, email);

        flashcardRepository.delete(flashcard);
    }

    private Flashcard getOwnedFlashcard(Long flashcardId, String email) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();

        return flashcardRepository.findByIdAndUserId(flashcardId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Flashcard not found or access denied"
                ));
    }
}
