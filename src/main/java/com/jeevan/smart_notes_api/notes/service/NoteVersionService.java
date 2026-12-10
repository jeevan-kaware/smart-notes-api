
package com.jeevan.smart_notes_api.notes.service;

import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.dto.response.NoteVersionResponse;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.entity.NoteVersion;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.notes.repository.NoteVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteVersionService {

    private final NoteRepository noteRepository;
    private final NoteVersionRepository versionRepository;

    public NoteVersionService(
            NoteRepository noteRepository,
            NoteVersionRepository versionRepository
    ) {
        this.noteRepository = noteRepository;
        this.versionRepository = versionRepository;
    }

    @Transactional
    public NoteVersionResponse createCheckpoint(
            Long noteId,
            String email
    ) {
        Note note = getOwnedNote(noteId, email);

        Long userId = note.getUser().getId();

        var latest = versionRepository
                .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
                        noteId, userId
                );

        // Avoid storing identical consecutive snapshots.
        if (latest.isPresent()) {
            NoteVersion previous = latest.get();

            if (previous.getTitle().equals(note.getTitle())
                    && java.util.Objects.equals(
                    previous.getContent(), note.getContent())) {
                return mapToResponse(previous);
            }
        }

        int nextVersion = latest
                .map(version -> version.getVersionNumber() + 1)
                .orElse(1);

        NoteVersion version = new NoteVersion();
        version.setNoteId(noteId);
        version.setUserId(userId);
        version.setVersionNumber(nextVersion);
        version.setTitle(note.getTitle());
        version.setContent(note.getContent());

        return mapToResponse(versionRepository.save(version));
    }

    @Transactional(readOnly = true)
    public List<NoteVersionResponse> getHistory(
            Long noteId,
            String email
    ) {
        Note note = getOwnedNote(noteId, email);
        Long userId = note.getUser().getId();

        return versionRepository
                .findByNoteIdAndUserIdOrderByVersionNumberDesc(
                        noteId, userId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NoteVersionResponse getVersion(
            Long noteId,
            Long versionId,
            String email
    ) {
        Note note = getOwnedNote(noteId, email);
        Long userId = note.getUser().getId();

        NoteVersion version = versionRepository
                .findByIdAndNoteIdAndUserId(
                        versionId, noteId, userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Note version not found"
                        )
                );

        return mapToResponse(version);
    }

    private Note getOwnedNote(Long noteId, String email) {
        return noteRepository
                .findByIdAndUserEmail(noteId, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Note not found")
                );
    }

    private NoteVersionResponse mapToResponse(NoteVersion version) {
        return new NoteVersionResponse(
                version.getId(),
                version.getNoteId(),
                version.getVersionNumber(),
                version.getTitle(),
                version.getContent(),
                version.getCreatedAt()
        );
    }
    @Transactional
    public void createSnapshot(Note note) {

        Long noteId = note.getId();
        Long userId = note.getUser().getId();

        List<NoteVersion> versions =
                versionRepository.findVersionsForUpdate(noteId, userId);

        // Do not create duplicate consecutive snapshots.
        if (!versions.isEmpty()) {
            NoteVersion latest = versions.get(0);

            boolean sameContent =
                    latest.getTitle().equals(note.getTitle())
                            && java.util.Objects.equals(
                            latest.getContent(),
                            note.getContent()
                    );

            if (sameContent) {
                return;
            }
        }

        int nextVersion = versions.isEmpty()
                ? 1
                : versions.get(0).getVersionNumber() + 1;

        NoteVersion version = new NoteVersion();
        version.setNoteId(noteId);
        version.setUserId(userId);
        version.setVersionNumber(nextVersion);
        version.setTitle(note.getTitle());
        version.setContent(note.getContent());

        versionRepository.save(version);
    }
}
