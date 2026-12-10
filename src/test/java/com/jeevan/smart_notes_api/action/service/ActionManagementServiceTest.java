
package com.jeevan.smart_notes_api.action.service;

import com.jeevan.smart_notes_api.action.dto.request.ActionReviewRequest;
import com.jeevan.smart_notes_api.action.entity.*;
import com.jeevan.smart_notes_api.action.repository.KnowledgeActionRepository;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionManagementServiceTest {

    @Mock KnowledgeActionRepository actionRepository;
    @Mock NoteRepository noteRepository;
    @Mock UserRepository userRepository;
    @Mock User user;
    @Mock Note note;

    private ActionManagementService service;

    private final String email = "test@example.com";
    private final Long userId = 20L;
    private final Long noteId = 10L;
    private final Long actionId = 30L;

    @BeforeEach
    void setUp() {
        service = new ActionManagementService(
                actionRepository,
                noteRepository,
                userRepository
        );

        lenient().when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));
        lenient().when(user.getId()).thenReturn(userId);

        lenient().when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.of(note));
        lenient().when(note.getUser()).thenReturn(user);
    }

    private KnowledgeAction createAction(
            ActionType type,
            ActionStatus status
    ) {
        KnowledgeAction action = new KnowledgeAction();
        action.setNoteId(noteId);
        action.setUserId(userId);
        action.setActionType(type);
        action.setTitle("Complete Java project");
        action.setDescription("Project work");
        action.setSourceEvidence("I must complete my Java project.");
        action.setStatus(status);
        return action;
    }

    @Test
    void getNoteActions_shouldReturnActions() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of(action));

        var result = service.getNoteActions(noteId, email);

        assertEquals(1, result.size());
        assertEquals(ActionType.TASK, result.get(0).actionType());
    }

    @Test
    void getNoteActions_shouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getNoteActions(noteId, email)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getUserActions_shouldReturnAllActionsWhenStatusIsNull() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository.findByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(action));

        var result = service.getUserActions(email, null);

        assertEquals(1, result.size());
        verify(actionRepository)
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Test
    void getUserActions_shouldFilterByStatus() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.APPROVED
        );

        when(actionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                userId, ActionStatus.APPROVED
        )).thenReturn(List.of(action));

        var result = service.getUserActions(email, ActionStatus.APPROVED);

        assertEquals(1, result.size());
        assertEquals(ActionStatus.APPROVED, result.get(0).status());
    }

    @Test
    void getUserActions_shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getUserActions(email, null)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void reviewAction_shouldApprovePendingAction() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ActionReviewRequest request = new ActionReviewRequest(
                ActionStatus.APPROVED,
                "Reviewed and approved"
        );

        var result = service.reviewAction(actionId, email, request);

        assertEquals(ActionStatus.APPROVED, result.status());
        assertEquals("Reviewed and approved", result.reviewNote());
        assertNotNull(result.reviewedAt());
    }

    @Test
    void reviewAction_shouldDismissPendingAction() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.reviewAction(
                actionId,
                email,
                new ActionReviewRequest(ActionStatus.DISMISSED, "Not relevant")
        );

        assertEquals(ActionStatus.DISMISSED, result.status());
        assertEquals("Not relevant", result.reviewNote());
    }

    @Test
    void reviewAction_shouldRejectAlreadyReviewedAction() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.APPROVED
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reviewAction(
                        actionId,
                        email,
                        new ActionReviewRequest(ActionStatus.DISMISSED, null)
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void reviewAction_shouldRejectInvalidReviewStatus() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reviewAction(
                        actionId,
                        email,
                        new ActionReviewRequest(ActionStatus.COMPLETED, null)
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void reviewAction_shouldRejectMissingAction() {
        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reviewAction(
                        actionId,
                        email,
                        new ActionReviewRequest(ActionStatus.APPROVED, null)
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void reviewAction_shouldRejectMissingUser() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reviewAction(
                        actionId,
                        email,
                        new ActionReviewRequest(ActionStatus.APPROVED, null)
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void completeAction_shouldCompleteApprovedTask() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.APPROVED
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any(KnowledgeAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.completeAction(actionId, email);

        assertEquals(ActionStatus.COMPLETED, result.status());
        assertNotNull(result.completedAt());
    }

    @Test
    void completeAction_shouldRejectNonTaskAction() {
        KnowledgeAction action = createAction(
                ActionType.DECISION, ActionStatus.APPROVED
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeAction(actionId, email)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void completeAction_shouldRejectPendingTask() {
        KnowledgeAction action = createAction(
                ActionType.TASK, ActionStatus.PENDING
        );

        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.of(action));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeAction(actionId, email)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(actionRepository, never()).save(any());
    }

    @Test
    void completeAction_shouldRejectMissingAction() {
        when(actionRepository.findByIdAndUserId(actionId, userId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeAction(actionId, email)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void completeAction_shouldRejectMissingUser() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.completeAction(actionId, email)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
