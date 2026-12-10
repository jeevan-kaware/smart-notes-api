
package com.jeevan.smart_notes_api.search.service;

import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.search.dto.response.SemanticSearchResponse;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SemanticSearchService {

    private final VectorStoreService vectorStoreService;
    private final UserRepository userRepository;
    private final NoteRepository noteRepository;

    public SemanticSearchService(
            VectorStoreService vectorStoreService,
            UserRepository userRepository,
            NoteRepository noteRepository
    ) {
        this.vectorStoreService = vectorStoreService;
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<SemanticSearchResponse> search(
            String query,
            int topK,
            String email
    ) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        List<Document> documents =
                vectorStoreService.searchNotes(
                        query.trim(),
                        user.getId(),
                        topK
                );

        List<SemanticSearchResponse> results =
                new ArrayList<>();

        for (Document document : documents) {

            Map<String, Object> metadata =
                    document.getMetadata();

            Object noteIdValue = metadata.get("noteId");

            if (noteIdValue == null) {
                continue;
            }

            Long noteId = Long.valueOf(
                    noteIdValue.toString()
            );

            noteRepository.findByIdAndUserEmail(noteId, email)
                    .ifPresent(note -> results.add(
                            mapToResponse(note)
                    ));
        }

        return results;
    }

    private SemanticSearchResponse mapToResponse(Note note) {
        return new SemanticSearchResponse(
                note.getId(),
                note.getTitle(),
                note.getContent()
        );
    }
}
