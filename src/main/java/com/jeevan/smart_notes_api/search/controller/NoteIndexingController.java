
package com.jeevan.smart_notes_api.search.controller;

import com.jeevan.smart_notes_api.search.service.NoteIndexingService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class NoteIndexingController {

    private final NoteIndexingService noteIndexingService;

    public NoteIndexingController(
            NoteIndexingService noteIndexingService
    ) {
        this.noteIndexingService = noteIndexingService;
    }

    @PostMapping("/reindex")
    public ResponseEntity<Map<String, Object>> reindexNotes(
            Authentication authentication
    ) {
        int indexedCount = noteIndexingService.indexUserNotes(
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "Notes indexed successfully",
                        "indexedNotes", indexedCount
                )
        );
    }
}
