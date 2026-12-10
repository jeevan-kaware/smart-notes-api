
package com.jeevan.smart_notes_api.search.service;

import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteIndexingService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final VectorStoreService vectorStoreService;

    public NoteIndexingService(
            NoteRepository noteRepository,
            UserRepository userRepository,
            VectorStoreService vectorStoreService
    ) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.vectorStoreService = vectorStoreService;
    }

    @Transactional
    public int indexUserNotes(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        List<Note> notes = noteRepository.findByUserEmail(email);

        for (Note note : notes) {
            vectorStoreService.replaceNote(
                    note.getId(),
                    user.getId(),
                    note.getTitle(),
                    note.getContent()
            );
        }

        return notes.size();
    }
}
