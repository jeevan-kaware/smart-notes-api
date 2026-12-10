
package com.jeevan.smart_notes_api.learning.revision.controller;

import com.jeevan.smart_notes_api.learning.revision.dto.response.RevisionScheduleResponse;
import com.jeevan.smart_notes_api.learning.revision.service.RevisionScheduleService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/revisions")
public class RevisionScheduleController {

    private final RevisionScheduleService revisionService;

    public RevisionScheduleController(
            RevisionScheduleService revisionService
    ) {
        this.revisionService = revisionService;
    }

    @GetMapping("/due")
    public ResponseEntity<List<RevisionScheduleResponse>> getDueRevisions(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                revisionService.getDueRevisions(authentication.getName())
        );
    }

    @GetMapping("/schedules")
    public ResponseEntity<List<RevisionScheduleResponse>> getAllSchedules(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                revisionService.getAllSchedules(authentication.getName())
        );
    }

    @GetMapping("/flashcards/{flashcardId}")
    public ResponseEntity<RevisionScheduleResponse> getSchedule(
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                revisionService.getSchedule(
                        flashcardId, authentication.getName()
                )
        );
    }

    @PostMapping("/flashcards/{flashcardId}/schedule")
    public ResponseEntity<RevisionScheduleResponse> createOrResetSchedule(
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                revisionService.createOrResetSchedule(
                        flashcardId, authentication.getName()
                )
        );
    }

    @PatchMapping("/flashcards/{flashcardId}/complete")
    public ResponseEntity<RevisionScheduleResponse> completeRevision(
            @PathVariable Long flashcardId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                revisionService.completeRevision(
                        flashcardId, authentication.getName()
                )
        );
    }
}
