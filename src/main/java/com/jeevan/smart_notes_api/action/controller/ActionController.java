
package com.jeevan.smart_notes_api.action.controller;

import com.jeevan.smart_notes_api.action.dto.request.ActionReviewRequest;
import com.jeevan.smart_notes_api.action.dto.response.ActionExtractionResponse;
import com.jeevan.smart_notes_api.action.dto.response.ActionResponse;
import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.service.ActionExtractionService;
import com.jeevan.smart_notes_api.action.service.ActionManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ActionController {

    private final ActionExtractionService extractionService;
    private final ActionManagementService managementService;

    public ActionController(
            ActionExtractionService extractionService,
            ActionManagementService managementService
    ) {
        this.extractionService = extractionService;
        this.managementService = managementService;
    }

    // Extract tasks, deadlines and decisions from a note.
    @PostMapping("/notes/{noteId}/actions/extract")
    public ResponseEntity<ActionExtractionResponse> extractActions(
            @PathVariable Long noteId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(extractionService.extractActions(noteId, currentEmail()));
    }

    // Get all actions belonging to a specific note.
    @GetMapping("/notes/{noteId}/actions")
    public ResponseEntity<List<ActionResponse>> getNoteActions(
            @PathVariable Long noteId
    ) {
        return ResponseEntity.ok(
                managementService.getNoteActions(noteId, currentEmail())
        );
    }

    // Get all user actions, optionally filtered by status.
    @GetMapping("/actions")
    public ResponseEntity<List<ActionResponse>> getUserActions(
            @RequestParam(required = false) ActionStatus status
    ) {
        return ResponseEntity.ok(
                managementService.getUserActions(currentEmail(), status)
        );
    }

    // Approve or dismiss a pending action.
    @PatchMapping("/actions/{actionId}/review")
    public ResponseEntity<ActionResponse> reviewAction(
            @PathVariable Long actionId,
            @Valid @RequestBody ActionReviewRequest request
    ) {
        return ResponseEntity.ok(
                managementService.reviewAction(
                        actionId, currentEmail(), request
                )
        );
    }

    // Mark an approved task as completed.
    @PatchMapping("/actions/{actionId}/complete")
    public ResponseEntity<ActionResponse> completeAction(
            @PathVariable Long actionId
    ) {
        return ResponseEntity.ok(
                managementService.completeAction(actionId, currentEmail())
        );
    }

    private String currentEmail() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required"
            );
        }

        return authentication.getName();
    }
}
