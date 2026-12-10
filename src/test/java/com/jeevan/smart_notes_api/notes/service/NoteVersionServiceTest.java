
package com.jeevan.smart_notes_api.notes.service;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.dto.response.NoteVersionResponse;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.entity.NoteVersion;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.notes.repository.NoteVersionRepository;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteVersionServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private NoteVersionRepository versionRepository;

    @InjectMocks
    private NoteVersionService noteVersionService;

    private User user;
    private Note note;

    private static final Long NOTE_ID = 100L;
    private static final Long USER_ID = 10L;
    private static final Long VERSION_ID = 500L;
    private static final String EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        user = mock(User.class);
        lenient().when(user.getId()).thenReturn(USER_ID);

        note = new Note(
                NOTE_ID,
                "Java Notes",
                "Java content",
                user,
                LocalDateTime.now()
        );
    }


    private NoteVersion createVersion(
            Long id,
            Integer versionNumber,
            String title,
            String content
    ) {
        NoteVersion version = new NoteVersion();

        ReflectionTestUtils.setField(version, "id", id);

        version.setNoteId(NOTE_ID);
        version.setUserId(USER_ID);
        version.setVersionNumber(versionNumber);
        version.setTitle(title);
        version.setContent(content);

        return version;
    }


    // --------------------------------------------------
    // CREATE CHECKPOINT
    // --------------------------------------------------

    @Test
    void createCheckpoint_shouldCreateFirstVersion() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(Optional.empty());

        when(versionRepository.save(any(NoteVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NoteVersionResponse result =
                noteVersionService.createCheckpoint(NOTE_ID, EMAIL);

        assertNotNull(result);
        assertEquals(NOTE_ID, result.noteId());
        assertEquals(1, result.versionNumber());
        assertEquals("Java Notes", result.title());
        assertEquals("Java content", result.content());

        verify(versionRepository).save(any(NoteVersion.class));
    }

    @Test
    void createCheckpoint_shouldCreateNextVersion() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                2,
                "Old Title",
                "Old content"
        );

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(Optional.of(previous));

        when(versionRepository.save(any(NoteVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NoteVersionResponse result =
                noteVersionService.createCheckpoint(NOTE_ID, EMAIL);

        assertEquals(3, result.versionNumber());
        assertEquals("Java Notes", result.title());

        verify(versionRepository).save(any(NoteVersion.class));
    }

    @Test
    void createCheckpoint_shouldNotSaveDuplicateSnapshot() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                1,
                "Java Notes",
                "Java content"
        );

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(Optional.of(previous));

        NoteVersionResponse result =
                noteVersionService.createCheckpoint(NOTE_ID, EMAIL);

        assertEquals(1, result.versionNumber());
        assertEquals("Java Notes", result.title());

        verify(versionRepository, never()).save(any());
    }

    @Test
    void createCheckpoint_shouldCreateVersionWhenOnlyTitleChanges() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                1,
                "Old Title",
                "Java content"
        );

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(Optional.of(previous));

        when(versionRepository.save(any(NoteVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NoteVersionResponse result =
                noteVersionService.createCheckpoint(NOTE_ID, EMAIL);

        assertEquals(2, result.versionNumber());

        verify(versionRepository).save(any(NoteVersion.class));
    }

    @Test
    void createCheckpoint_shouldThrowWhenNoteNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteVersionService.createCheckpoint(NOTE_ID, EMAIL)
        );

        verifyNoInteractions(versionRepository);
    }

    // --------------------------------------------------
    // GET HISTORY
    // --------------------------------------------------

    @Test
    void getHistory_shouldReturnVersionHistory() {
        NoteVersion first = createVersion(
                1L,
                2,
                "Updated Title",
                "Updated content"
        );

        NoteVersion second = createVersion(
                2L,
                1,
                "Java Notes",
                "Java content"
        );

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(List.of(first, second));

        List<NoteVersionResponse> result =
                noteVersionService.getHistory(NOTE_ID, EMAIL);

        assertEquals(2, result.size());
        assertEquals(2, result.get(0).versionNumber());
        assertEquals(1, result.get(1).versionNumber());
    }

    @Test
    void getHistory_shouldReturnEmptyListWhenNoVersionsExist() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository
                .findByNoteIdAndUserIdOrderByVersionNumberDesc(
                        NOTE_ID,
                        USER_ID
                ))
                .thenReturn(List.of());

        List<NoteVersionResponse> result =
                noteVersionService.getHistory(NOTE_ID, EMAIL);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getHistory_shouldThrowWhenNoteNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteVersionService.getHistory(NOTE_ID, EMAIL)
        );

        verifyNoInteractions(versionRepository);
    }

    // --------------------------------------------------
    // GET SPECIFIC VERSION
    // --------------------------------------------------

    @Test
    void getVersion_shouldReturnRequestedVersion() {
        NoteVersion version = createVersion(
                VERSION_ID,
                2,
                "Updated Java",
                "Updated content"
        );

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository.findByIdAndNoteIdAndUserId(
                VERSION_ID,
                NOTE_ID,
                USER_ID
        )).thenReturn(Optional.of(version));

        NoteVersionResponse result = noteVersionService.getVersion(
                NOTE_ID,
                VERSION_ID,
                EMAIL
        );

        assertEquals(VERSION_ID, result.versionId());
        assertEquals(NOTE_ID, result.noteId());
        assertEquals(2, result.versionNumber());
        assertEquals("Updated Java", result.title());
        assertEquals("Updated content", result.content());
    }

    @Test
    void getVersion_shouldThrowWhenVersionNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(versionRepository.findByIdAndNoteIdAndUserId(
                VERSION_ID,
                NOTE_ID,
                USER_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteVersionService.getVersion(
                        NOTE_ID,
                        VERSION_ID,
                        EMAIL
                )
        );
    }

    @Test
    void getVersion_shouldThrowWhenNoteNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteVersionService.getVersion(
                        NOTE_ID,
                        VERSION_ID,
                        EMAIL
                )
        );

        verifyNoInteractions(versionRepository);
    }

    // --------------------------------------------------
    // CREATE SNAPSHOT
    // --------------------------------------------------

    @Test
    void createSnapshot_shouldCreateFirstSnapshot() {
        when(versionRepository.findVersionsForUpdate(NOTE_ID, USER_ID))
                .thenReturn(List.of());

        noteVersionService.createSnapshot(note);

        verify(versionRepository).save(argThat(version ->
                version.getNoteId().equals(NOTE_ID)
                        && version.getUserId().equals(USER_ID)
                        && version.getVersionNumber() == 1
                        && version.getTitle().equals("Java Notes")
                        && version.getContent().equals("Java content")
        ));
    }

    @Test
    void createSnapshot_shouldCreateNextSnapshot() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                3,
                "Old Title",
                "Old content"
        );

        when(versionRepository.findVersionsForUpdate(NOTE_ID, USER_ID))
                .thenReturn(List.of(previous));

        noteVersionService.createSnapshot(note);

        verify(versionRepository).save(argThat(version ->
                version.getVersionNumber() == 4
                        && version.getTitle().equals("Java Notes")
                        && version.getContent().equals("Java content")
        ));
    }

    @Test
    void createSnapshot_shouldNotSaveDuplicateConsecutiveSnapshot() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                1,
                "Java Notes",
                "Java content"
        );

        when(versionRepository.findVersionsForUpdate(NOTE_ID, USER_ID))
                .thenReturn(List.of(previous));

        noteVersionService.createSnapshot(note);

        verify(versionRepository, never()).save(any());
    }

    @Test
    void createSnapshot_shouldSaveWhenOnlyContentChanges() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                1,
                "Java Notes",
                "Old content"
        );

        when(versionRepository.findVersionsForUpdate(NOTE_ID, USER_ID))
                .thenReturn(List.of(previous));

        noteVersionService.createSnapshot(note);

        verify(versionRepository).save(argThat(version ->
                version.getVersionNumber() == 2
                        && version.getContent().equals("Java content")
        ));
    }

    @Test
    void createSnapshot_shouldSaveWhenOnlyTitleChanges() {
        NoteVersion previous = createVersion(
                VERSION_ID,
                1,
                "Old Title",
                "Java content"
        );

        when(versionRepository.findVersionsForUpdate(NOTE_ID, USER_ID))
                .thenReturn(List.of(previous));

        noteVersionService.createSnapshot(note);

        verify(versionRepository).save(argThat(version ->
                version.getVersionNumber() == 2
                        && version.getTitle().equals("Java Notes")
        ));
    }
}
