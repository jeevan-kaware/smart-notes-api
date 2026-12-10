
package com.jeevan.smart_notes_api.action.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeevan.smart_notes_api.action.dto.response.ActionExtractionResponse;
import com.jeevan.smart_notes_api.action.dto.response.ActionResponse;
import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.entity.ActionType;
import com.jeevan.smart_notes_api.action.entity.KnowledgeAction;
import com.jeevan.smart_notes_api.action.repository.KnowledgeActionRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ActionExtractionService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final NoteRepository noteRepository;
    private final KnowledgeActionRepository actionRepository;

    public ActionExtractionService(
            ChatClient.Builder chatClientBuilder,
            ObjectMapper objectMapper,
            NoteRepository noteRepository,
            KnowledgeActionRepository actionRepository
    ) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.noteRepository = noteRepository;
        this.actionRepository = actionRepository;
    }

    @Transactional
    public ActionExtractionResponse extractActions(Long noteId, String email) {

        Note note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Note not found"
                ));

        Long userId = note.getUser().getId();

        String prompt = """
                You are a precise knowledge-to-action extraction assistant.

                Extract only explicitly supported information from the note.

                ALLOWED ACTION TYPES:

                1. TASK:
                   A specific action someone needs to perform.
                   Examples:
                   - I need to study Java.
                   - I must complete my project by 20 December 2026.
                   - Prepare for the interview by Friday.

                2. DEADLINE:
                   A standalone date-based commitment or event deadline
                   that does not describe a task someone must perform.
                   Examples:
                   - Project submission date is 20 December 2026.
                   - Application deadline is 15 December 2026.

                3. DECISION:
                   A decision explicitly made or recorded.
                   Examples:
                   - I have decided to use PostgreSQL.
                   - We selected Spring Boot for the backend.

                CLASSIFICATION RULES:

                - If a task has a deadline, create ONE TASK only.
                - Put its deadline in dueDate and rawDeadlineText.
                - Never create a separate DEADLINE for the same task.
                - Use DEADLINE only for an independent date commitment
                  that is not an action someone needs to perform.
                - A decision must not be classified as a TASK.
                - Do not convert intentions into completed actions.
                - Do not create actions from general information.
                - Do not invent tasks, dates or decisions.

                EVIDENCE RULES:

                - sourceEvidence must be copied exactly from the note.
                - sourceEvidence must be a continuous substring of the note.
                - Keep evidence as short as possible while preserving meaning.
                - Do not paraphrase sourceEvidence.
                - Do not create multiple actions from the same evidence
                  unless the note clearly describes separate actions.
                - Do not create duplicate actions with different titles.

                DATE RULES:

                - dueDate must be yyyy-MM-dd or null.
                - Convert a date only when the note provides an
                  unambiguous calendar date including its year.
                - Never guess the current year.
                - Never convert relative or vague expressions into
                  absolute dates.
                - If a task contains a relative deadline such as
                  today, tomorrow, next week, this weekend or soon,
                  preserve that exact deadline wording in rawDeadlineText.
                - If a task contains an explicit calendar date,
                  preserve its original date wording in rawDeadlineText.
                - If no deadline wording exists, use null.
                - If the deadline is unclear, preserve the original
                  wording and set dueDate to null.
                - A vague deadline must not be discarded.

                FIELD RULES:

                - actionType must be TASK, DEADLINE or DECISION.
                - title must be concise and actionable where appropriate.
                - description may be null.
                - confidence must be between 0 and 1.
                - Confidence is an estimate, not proof of correctness.
                - Return an empty actions array when nothing qualifies.

                Return ONLY valid JSON. Do not use Markdown fences.

                {
                  "actions": [
                    {
                      "actionType": "TASK",
                      "title": "Complete Spring Boot project",
                      "description": "Finish the project implementation",
                      "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026.",
                      "rawDeadlineText": "by 20 December 2026",
                      "dueDate": "2026-12-20",
                      "confidence": 0.90
                    }
                  ]
                }

                NOTE TITLE:
                %s

                NOTE CONTENT:
                %s
                """.formatted(note.getTitle(), note.getContent());

        try {
            String aiResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            JsonNode root = objectMapper.readTree(extractJson(aiResponse));
            JsonNode actionsNode = root.path("actions");

            if (!actionsNode.isArray()) {
                throw new IllegalArgumentException(
                        "AI response does not contain an actions array"
                );
            }

            List<KnowledgeAction> candidates = new ArrayList<>();

            for (JsonNode item : actionsNode) {
                KnowledgeAction action = buildAction(item, note, userId);

                if (action != null) {
                    candidates.add(action);
                }
            }

            List<KnowledgeAction> existingActions =
                    actionRepository.findByNoteIdAndUserIdOrderByCreatedAtDesc(
                            noteId,
                            userId
                    );

            // Collect all TASK evidence before processing any candidate.
            // This prevents DEADLINE duplicates even if AI returns
            // DEADLINE before TASK in its JSON response.
            Set<String> taskEvidence = candidates.stream()
                    .filter(action -> action.getActionType() == ActionType.TASK)
                    .map(action -> normalize(action.getSourceEvidence()))
                    .collect(Collectors.toSet());

            existingActions.stream()
                    .filter(action -> action.getActionType() == ActionType.TASK)
                    .map(action -> normalize(action.getSourceEvidence()))
                    .forEach(taskEvidence::add);

            List<KnowledgeAction> savedActions = new ArrayList<>();
            List<KnowledgeAction> batchActions = new ArrayList<>();

            for (KnowledgeAction action : candidates) {

                String evidence = normalize(action.getSourceEvidence());

                // A TASK already represents its associated deadline.
                if (action.getActionType() == ActionType.DEADLINE
                        && taskEvidence.contains(evidence)) {
                    continue;
                }

                if (isDuplicate(action, existingActions, batchActions)) {
                    continue;
                }

                KnowledgeAction saved = actionRepository.save(action);

                savedActions.add(saved);
                batchActions.add(saved);
            }

            List<ActionResponse> responses = savedActions.stream()
                    .map(this::toResponse)
                    .toList();

            return new ActionExtractionResponse(
                    noteId,
                    responses.size(),
                    countByType(responses, ActionType.TASK),
                    countByType(responses, ActionType.DEADLINE),
                    countByType(responses, ActionType.DECISION),
                    responses
            );

        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to extract actions from the note",
                    exception
            );
        }
    }

    private boolean isDuplicate(
            KnowledgeAction candidate,
            List<KnowledgeAction> existingActions,
            List<KnowledgeAction> batchActions
    ) {

        String candidateEvidence = normalize(candidate.getSourceEvidence());

        boolean existsInDatabase = existingActions.stream()
                .anyMatch(existing ->
                        existing.getActionType() == candidate.getActionType()
                                && normalize(existing.getSourceEvidence())
                                .equals(candidateEvidence)
                );

        boolean existsInBatch = batchActions.stream()
                .anyMatch(existing ->
                        existing.getActionType() == candidate.getActionType()
                                && normalize(existing.getSourceEvidence())
                                .equals(candidateEvidence)
                );

        return existsInDatabase || existsInBatch;
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    private KnowledgeAction buildAction(
            JsonNode item,
            Note note,
            Long userId
    ) {

        String typeText = textValue(item, "actionType");
        String title = textValue(item, "title");
        String evidence = textValue(item, "sourceEvidence");

        if (typeText == null || title == null || evidence == null) {
            return null;
        }

        String noteContent = note.getContent();

        if (noteContent == null || !noteContent.contains(evidence)) {
            return null;
        }

        ActionType type;

        try {
            type = ActionType.valueOf(
                    typeText.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            return null;
        }

        if (type != ActionType.TASK
                && type != ActionType.DEADLINE
                && type != ActionType.DECISION) {
            return null;
        }

        title = title.trim();

        if (title.isBlank()) {
            return null;
        }

        if (title.length() > 300) {
            title = title.substring(0, 300);
        }

        KnowledgeAction action = new KnowledgeAction();

        action.setNoteId(note.getId());
        action.setUserId(userId);
        action.setActionType(type);
        action.setTitle(title);
        action.setDescription(textValue(item, "description"));
        action.setSourceEvidence(evidence);
        action.setRawDeadlineText(textValue(item, "rawDeadlineText"));
        action.setStatus(ActionStatus.PENDING);

        String dateText = textValue(item, "dueDate");

        if (dateText != null) {
            try {
                action.setDueDate(LocalDate.parse(dateText));
            } catch (Exception ignored) {
                action.setDueDate(null);
            }
        }

        JsonNode confidenceNode = item.path("confidence");

        if (confidenceNode.isNumber()) {

            double confidence = confidenceNode.asDouble();

            if (Double.isFinite(confidence)
                    && confidence >= 0
                    && confidence <= 1) {
                action.setConfidence(confidence);
            }
        }

        return action;
    }

    private String extractJson(String response) {

        if (response == null || response.isBlank()) {
            throw new IllegalArgumentException("Empty AI response");
        }

        String cleaned = response.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }

        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');

        if (start < 0 || end < start) {
            throw new IllegalArgumentException("No JSON object found");
        }

        return cleaned.substring(start, end + 1);
    }

    private String textValue(JsonNode node, String field) {

        JsonNode value = node.get(field);

        if (value == null || value.isNull() || !value.isTextual()) {
            return null;
        }

        String text = value.asText().trim();

        return text.isBlank() ? null : text;
    }

    private int countByType(
            List<ActionResponse> actions,
            ActionType type
    ) {
        return (int) actions.stream()
                .filter(action -> action.actionType() == type)
                .count();
    }

    private ActionResponse toResponse(KnowledgeAction action) {

        return new ActionResponse(
                action.getId(),
                action.getNoteId(),
                action.getActionType(),
                action.getTitle(),
                action.getDescription(),
                action.getSourceEvidence(),
                action.getRawDeadlineText(),
                action.getDueDate(),
                action.getConfidence(),
                action.getStatus(),
                action.getCreatedAt(),
                action.getUpdatedAt(),
                action.getReviewedAt(),
                action.getCompletedAt(),
                action.getReviewNote()
        );
    }
}
