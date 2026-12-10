package com.jeevan.smart_notes_api.knowledge.controller;

import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeClaimResponse;
import com.jeevan.smart_notes_api.knowledge.service.KnowledgeClaimService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes/{noteId}/claims")
public class KnowledgeClaimController {

    private final KnowledgeClaimService claimService;

    public KnowledgeClaimController(
            KnowledgeClaimService claimService
    ) {
        this.claimService = claimService;
    }

    @PostMapping("/extract")
    public ResponseEntity<List<KnowledgeClaimResponse>> extractClaims(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        List<KnowledgeClaimResponse> claims =
                claimService.extractClaims(
                        noteId,
                        authentication.getName()
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(claims);
    }

    @GetMapping
    public ResponseEntity<List<KnowledgeClaimResponse>> getClaims(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                claimService.getNoteClaims(
                        noteId,
                        authentication.getName()
                )
        );
    }
}