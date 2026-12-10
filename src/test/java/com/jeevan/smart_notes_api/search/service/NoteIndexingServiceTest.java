
package com.jeevan.smart_notes_api.search.service;

import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteIndexingServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VectorStoreService vectorStoreService;

    @InjectMocks
    private NoteIndexingService noteIndexingService;

    private User user;

    private static final Long USER_ID = 10L;
    private static final Long NOTE_ID_1 = 100L;
    private static final Long NOTE_ID_2 = 200L;
    private static final String EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        user = mock(User.class);
        lenient().when(user.getId()).thenReturn(USER_ID);
    }

    private Note createNote(Long id, String title, String content) {
        return new Note(
                id,
                title,
                content,
                user,
                LocalDateTime.now()
        );
    }

    @Test
    void indexUserNotes_shouldIndexAllUserNotes() {

        Note first = createNote(
                NOTE_ID_1,
                "Java Notes",
                "Java content"
        );

        Note second = createNote(
                NOTE_ID_2,
                "Spring Notes",
                "Spring content"
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(first, second));

        int result = noteIndexingService.indexUserNotes(EMAIL);

        assertEquals(2, result);

        verify(vectorStoreService).replaceNote(
                NOTE_ID_1,
                USER_ID,
                "Java Notes",
                "Java content"
        );

        verify(vectorStoreService).replaceNote(
                NOTE_ID_2,
                USER_ID,
                "Spring Notes",
                "Spring content"
        );
    }

    @Test
    void indexUserNotes_shouldReturnZeroWhenNoNotesExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of());

        int result = noteIndexingService.indexUserNotes(EMAIL);

        assertEquals(0, result);

        verifyNoInteractions(vectorStoreService);
    }

    @Test
    void indexUserNotes_shouldIndexSingleNote() {

        Note note = createNote(
                NOTE_ID_1,
                "Java Basics",
                "Core Java concepts"
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        int result = noteIndexingService.indexUserNotes(EMAIL);

        assertEquals(1, result);

        verify(vectorStoreService, times(1)).replaceNote(
                NOTE_ID_1,
                USER_ID,
                "Java Basics",
                "Core Java concepts"
        );
    }

    @Test
    void indexUserNotes_shouldThrowWhenUserNotFound() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteIndexingService.indexUserNotes(EMAIL)
        );

        verifyNoInteractions(noteRepository);
        verifyNoInteractions(vectorStoreService);
    }

    @Test
    void indexUserNotes_shouldReturnExactNumberOfIndexedNotes() {

        List<Note> notes = List.of(
                createNote(1L, "Note 1", "Content 1"),
                createNote(2L, "Note 2", "Content 2"),
                createNote(3L, "Note 3", "Content 3")
        );

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(notes);

        int result = noteIndexingService.indexUserNotes(EMAIL);

        assertEquals(3, result);

        verify(vectorStoreService, times(3))
                .replaceNote(
                        anyLong(),
                        eq(USER_ID),
                        anyString(),
                        anyString()
                );
    }

    @Test
    void indexUserNotes_shouldNotIndexNotesWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteIndexingService.indexUserNotes(EMAIL)
        );

        verify(noteRepository, never()).findByUserEmail(anyString());

        verifyNoInteractions(vectorStoreService);
    }
}
