
package com.jeevan.smart_notes_api.action.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeevan.smart_notes_api.action.entity.*;
import com.jeevan.smart_notes_api.action.repository.KnowledgeActionRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.entity.Note.*;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.auth.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionExtractionServiceTest {

    @Mock ChatClient.Builder chatClientBuilder;
    @Mock ChatClient chatClient;
    @Mock ChatClient.ChatClientRequestSpec requestSpec;
    @Mock ChatClient.CallResponseSpec callResponseSpec;
    @Mock NoteRepository noteRepository;
    @Mock KnowledgeActionRepository actionRepository;
    @Mock Note note;
    @Mock User user;

    private ActionExtractionService service;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Long noteId = 10L;
    private final Long userId = 20L;
    private final String email = "test@example.com";

    @BeforeEach
    void setUp() {
        lenient().when(chatClientBuilder.build()).thenReturn(chatClient);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);

        service = new ActionExtractionService(
                chatClientBuilder,
                objectMapper,
                noteRepository,
                actionRepository
        );

        lenient().when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.of(note));
        lenient().when(note.getId()).thenReturn(noteId);
        lenient().when(note.getTitle()).thenReturn("Java Project");
        lenient().when(note.getContent()).thenReturn(
                "I must complete the Spring Boot project by 20 December 2026."
        );
        lenient().when(note.getUser()).thenReturn(user);
        lenient().when(user.getId()).thenReturn(userId);

        lenient().when(actionRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of());
    }

    private void mockAiResponse(String response) {
        when(callResponseSpec.content()).thenReturn(response);
    }

    @Test
    void extractActions_shouldExtractValidTask() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete Spring Boot project",
                    "description": "Finish implementation",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026.",
                    "rawDeadlineText": "by 20 December 2026",
                    "dueDate": "2026-12-20",
                    "confidence": 0.90
                  }]
                }
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.extractActions(noteId, email);

        assertEquals(1, result.extractedCount());
        assertEquals(1, result.taskCount());
        assertEquals(0, result.deadlineCount());
        assertEquals(0, result.decisionCount());

        KnowledgeAction saved = captureSavedAction();
        assertEquals(ActionType.TASK, saved.getActionType());
        assertEquals(ActionStatus.PENDING, saved.getStatus());
        assertEquals(LocalDate.of(2026, 12, 20), saved.getDueDate());
        assertEquals(0.90, saved.getConfidence());
    }

    @Test
    void extractActions_shouldExtractAllThreeActionTypes() {
        String content = "I must study Java. Application deadline is 15 December 2026. I have decided to use PostgreSQL.";
        when(note.getContent()).thenReturn(content);

        mockAiResponse("""
                {
                  "actions": [
                    {
                      "actionType": "TASK",
                      "title": "Study Java",
                      "sourceEvidence": "I must study Java.",
                      "confidence": 0.8
                    },
                    {
                      "actionType": "DEADLINE",
                      "title": "Application deadline",
                      "sourceEvidence": "Application deadline is 15 December 2026.",
                      "dueDate": "2026-12-15",
                      "confidence": 0.9
                    },
                    {
                      "actionType": "DECISION",
                      "title": "Use PostgreSQL",
                      "sourceEvidence": "I have decided to use PostgreSQL.",
                      "confidence": 0.95
                    }
                  ]
                }
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.extractActions(noteId, email);

        assertEquals(3, result.extractedCount());
        assertEquals(1, result.taskCount());
        assertEquals(1, result.deadlineCount());
        assertEquals(1, result.decisionCount());
    }

    @Test
    void extractActions_shouldReturnEmptyWhenAiReturnsNoActions() {
        mockAiResponse("""
                {"actions":[]}
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void extractActions_shouldRejectMissingNote() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.extractActions(noteId, email)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(chatClient);
    }

    @Test
    void extractActions_shouldRejectInvalidJson() {
        mockAiResponse("This is not valid JSON");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.extractActions(noteId, email)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
    }

    @Test
    void extractActions_shouldRejectEmptyAiResponse() {
        mockAiResponse("  ");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.extractActions(noteId, email)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
    }

    @Test
    void extractActions_shouldRejectResponseWithoutActionsArray() {
        mockAiResponse("""
                {"result":"nothing"}
                """);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.extractActions(noteId, email)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
    }

    @Test
    void extractActions_shouldIgnoreEvidenceNotPresentInNote() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Study Python",
                    "sourceEvidence": "I must study Python."
                  }]
                }
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void extractActions_shouldIgnoreMissingRequiredFields() {
        mockAiResponse("""
                {
                  "actions": [
                    {"actionType":"TASK","title":"Study"},
                    {"actionType":"TASK","sourceEvidence":"I must complete the Spring Boot project by 20 December 2026."},
                    {"title":"Study","sourceEvidence":"I must complete the Spring Boot project by 20 December 2026."}
                  ]
                }
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void extractActions_shouldIgnoreUnsupportedActionType() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "REMINDER",
                    "title": "Project reminder",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026."
                  }]
                }
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
    }

    @Test
    void extractActions_shouldIgnoreBlankTitle() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "   ",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026."
                  }]
                }
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
    }

    @Test
    void extractActions_shouldTrimAndLimitLongTitle() {
        String longTitle = "A".repeat(350);

        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "%s",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026."
                  }]
                }
                """.formatted(longTitle));

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.extractActions(noteId, email);

        KnowledgeAction saved = captureSavedAction();
        assertEquals(300, saved.getTitle().length());
    }

    @Test
    void extractActions_shouldSetInvalidDateToNull() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete project",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026.",
                    "dueDate": "invalid-date"
                  }]
                }
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.extractActions(noteId, email);

        assertNull(captureSavedAction().getDueDate());
    }

    @Test
    void extractActions_shouldIgnoreInvalidConfidence() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete project",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026.",
                    "confidence": 2.5
                  }]
                }
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.extractActions(noteId, email);

        assertNull(captureSavedAction().getConfidence());
    }

    @Test
    void extractActions_shouldIgnoreNonNumericConfidence() {
        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete project",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026.",
                    "confidence": "high"
                  }]
                }
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.extractActions(noteId, email);

        assertNull(captureSavedAction().getConfidence());
    }

    @Test
    void extractActions_shouldSkipExistingDuplicate() {
        KnowledgeAction existing = new KnowledgeAction();
        existing.setActionType(ActionType.TASK);
        existing.setSourceEvidence(
                "I must complete the Spring Boot project by 20 December 2026."
        );

        when(actionRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of(existing));

        mockAiResponse("""
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete project",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026."
                  }]
                }
                """);

        var result = service.extractActions(noteId, email);

        assertEquals(0, result.extractedCount());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void extractActions_shouldSkipDuplicateWithinSameBatch() {
        String evidence = "I must complete the Spring Boot project by 20 December 2026.";

        mockAiResponse("""
                {
                  "actions": [
                    {
                      "actionType": "TASK",
                      "title": "Complete project",
                      "sourceEvidence": "%s"
                    },
                    {
                      "actionType": "TASK",
                      "title": "Finish project",
                      "sourceEvidence": "%s"
                    }
                  ]
                }
                """.formatted(evidence, evidence));

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.extractActions(noteId, email);

        assertEquals(1, result.extractedCount());
        verify(actionRepository, times(1)).save(any(KnowledgeAction.class));
    }

    @Test
    void extractActions_shouldSkipDeadlineWhenMatchingTaskExistsInBatch() {
        String evidence = "I must complete the Spring Boot project by 20 December 2026.";

        mockAiResponse("""
                {
                  "actions": [
                    {
                      "actionType": "DEADLINE",
                      "title": "Project deadline",
                      "sourceEvidence": "%s"
                    },
                    {
                      "actionType": "TASK",
                      "title": "Complete project",
                      "sourceEvidence": "%s"
                    }
                  ]
                }
                """.formatted(evidence, evidence));

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.extractActions(noteId, email);

        assertEquals(1, result.extractedCount());
        assertEquals(1, result.taskCount());
        assertEquals(0, result.deadlineCount());
    }

    @Test
    void extractActions_shouldHandleMarkdownJsonFence() {
        mockAiResponse("""
                ```json
                {
                  "actions": [{
                    "actionType": "TASK",
                    "title": "Complete project",
                    "sourceEvidence": "I must complete the Spring Boot project by 20 December 2026."
                  }]
                }
                ```
                """);

        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.extractActions(noteId, email);

        assertEquals(1, result.extractedCount());
    }

    @Test
    void extractActions_shouldWrapAiExceptionAsBadGateway() {
        when(callResponseSpec.content())
                .thenThrow(new RuntimeException("AI unavailable"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.extractActions(noteId, email)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
    }

    private KnowledgeAction captureSavedAction() {
        var captor = org.mockito.ArgumentCaptor.forClass(KnowledgeAction.class);
        verify(actionRepository).save(captor.capture());
        return captor.getValue();
    }
}
