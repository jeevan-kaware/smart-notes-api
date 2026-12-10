package com.jeevan.smart_notes_api.knowledge.controller;

import com.jeevan.smart_notes_api.knowledge.dto.request.ConflictReviewRequest;
import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeConflictResponse;
import com.jeevan.smart_notes_api.knowledge.service.KnowledgeConflictService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes/{noteId}/conflicts")
public class KnowledgeConflictController {

    private final KnowledgeConflictService conflictService;

    public KnowledgeConflictController(
            KnowledgeConflictService conflictService
    ) {
        this.conflictService = conflictService;
    }

    @PostMapping("/detect")
    public ResponseEntity<List<KnowledgeConflictResponse>> detectConflicts(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        List<KnowledgeConflictResponse> conflicts =
                conflictService.detectConflicts(
                        noteId,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(conflicts);
    }

    @GetMapping
    public ResponseEntity<List<KnowledgeConflictResponse>> getConflicts(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                conflictService.getConflicts(
                        noteId,
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{conflictId}/review")
    public ResponseEntity<KnowledgeConflictResponse> reviewConflict(
            @PathVariable Long noteId,
            @PathVariable Long conflictId,
            @Valid @RequestBody ConflictReviewRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                conflictService.reviewConflict(
                        noteId,
                        conflictId,
                        request,
                        authentication.getName()
                )
        );
    }
}