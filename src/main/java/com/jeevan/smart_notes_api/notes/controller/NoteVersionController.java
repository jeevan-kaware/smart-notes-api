
package com.jeevan.smart_notes_api.notes.controller;

import com.jeevan.smart_notes_api.notes.dto.response.NoteVersionResponse;
import com.jeevan.smart_notes_api.notes.service.NoteVersionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes/{noteId}/versions")
public class NoteVersionController {

    private final NoteVersionService noteVersionService;

    public NoteVersionController(NoteVersionService noteVersionService) {
        this.noteVersionService = noteVersionService;
    }

    @PostMapping("/checkpoint")
    public ResponseEntity<NoteVersionResponse> createCheckpoint(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        NoteVersionResponse response =
                noteVersionService.createCheckpoint(
                        noteId, authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<NoteVersionResponse>> getHistory(
            @PathVariable Long noteId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                noteVersionService.getHistory(
                        noteId, authentication.getName()
                )
        );
    }

    @GetMapping("/{versionId}")
    public ResponseEntity<NoteVersionResponse> getVersion(
            @PathVariable Long noteId,
            @PathVariable Long versionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                noteVersionService.getVersion(
                        noteId, versionId, authentication.getName()
                )
        );
    }
}
