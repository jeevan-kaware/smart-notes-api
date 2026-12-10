
package com.jeevan.smart_notes_api.action.service;

import com.jeevan.smart_notes_api.action.dto.request.ActionReviewRequest;
import com.jeevan.smart_notes_api.action.dto.response.ActionResponse;
import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.entity.ActionType;
import com.jeevan.smart_notes_api.action.entity.KnowledgeAction;
import com.jeevan.smart_notes_api.action.repository.KnowledgeActionRepository;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActionManagementService {

    private final KnowledgeActionRepository actionRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public ActionManagementService(
            KnowledgeActionRepository actionRepository,
            NoteRepository noteRepository,
            UserRepository userRepository
    ) {
        this.actionRepository = actionRepository;
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ActionResponse> getNoteActions(Long noteId, String email) {

        var note = noteRepository.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Note not found"
                ));

        return actionRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                        noteId, note.getUser().getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActionResponse> getUserActions(
            String email,
            ActionStatus status
    ) {
        User user = getUser(email);

        List<KnowledgeAction> actions = status == null
                ? actionRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                : actionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                user.getId(), status
        );

        return actions.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ActionResponse reviewAction(
            Long actionId,
            String email,
            ActionReviewRequest request
    ) {
        User user = getUser(email);

        KnowledgeAction action = getOwnedAction(actionId, user.getId());

        if (action.getStatus() != ActionStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending actions can be reviewed"
            );
        }

        if (request.status() != ActionStatus.APPROVED
                && request.status() != ActionStatus.DISMISSED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review status must be APPROVED or DISMISSED"
            );
        }

        action.setStatus(request.status());
        action.setReviewNote(request.reviewNote());
        action.setReviewedAt(LocalDateTime.now());

        return toResponse(actionRepository.save(action));
    }

    @Transactional
    public ActionResponse completeAction(Long actionId, String email) {

        User user = getUser(email);
        KnowledgeAction action = getOwnedAction(actionId, user.getId());

        if (action.getActionType() != ActionType.TASK) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only TASK actions can be marked completed"
            );
        }

        if (action.getStatus() != ActionStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only approved tasks can be completed"
            );
        }

        action.setStatus(ActionStatus.COMPLETED);
        action.setCompletedAt(LocalDateTime.now());

        return toResponse(actionRepository.save(action));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));
    }

    private KnowledgeAction getOwnedAction(Long actionId, Long userId) {
        return actionRepository.findByIdAndUserId(actionId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Action not found"
                ));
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
