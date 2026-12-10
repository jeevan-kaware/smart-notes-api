
package com.jeevan.smart_notes_api.search.service;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import com.jeevan.smart_notes_api.search.dto.response.SemanticSearchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.document.Document;
import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SemanticSearchServiceTest {

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private User user;

    @InjectMocks
    private SemanticSearchService semanticSearchService;

    private static final String EMAIL = "test@example.com";
    private static final Long USER_ID = 10L;
    private static final Long NOTE_ID = 100L;

    @BeforeEach
    void setUp() {
        lenient().when(user.getId()).thenReturn(USER_ID);
        lenient().when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));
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

    private Document createDocument(Object noteId) {
        return new Document(
                "Relevant search result",
                Map.of("noteId", noteId)
        );
    }

    @Test
    void searchShouldReturnMatchingNotes() {
        Note note = createNote(NOTE_ID, "Java Notes", "Spring Boot concepts");

        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of(createDocument(NOTE_ID)));

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        List<SemanticSearchResponse> results =
                semanticSearchService.search("java", 5, EMAIL);

        assertEquals(1, results.size());
        assertEquals(NOTE_ID, results.get(0).getNoteId());
        assertEquals("Java Notes", results.get(0).getTitle());
        assertEquals("Spring Boot concepts", results.get(0).getContent());
    }

    @Test
    void searchShouldTrimQueryBeforeSearching() {
        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of());

        List<SemanticSearchResponse> results =
                semanticSearchService.search("  java  ", 5, EMAIL);

        assertTrue(results.isEmpty());

        verify(vectorStoreService)
                .searchNotes("java", USER_ID, 5);
    }

    @Test
    void searchShouldRejectNullQuery() {
        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.search(null, 5, EMAIL)
        );

        verifyNoInteractions(userRepository, vectorStoreService, noteRepository);
    }

    @Test
    void searchShouldRejectBlankQuery() {
        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.search("   ", 5, EMAIL)
        );

        verifyNoInteractions(userRepository, vectorStoreService, noteRepository);
    }

    @Test
    void searchShouldRejectTopKBelowMinimum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.search("java", 0, EMAIL)
        );

        verifyNoInteractions(userRepository, vectorStoreService, noteRepository);
    }

    @Test
    void searchShouldRejectTopKAboveMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.search("java", 21, EMAIL)
        );

        verifyNoInteractions(userRepository, vectorStoreService, noteRepository);
    }

    @Test
    void searchShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> semanticSearchService.search("java", 5, EMAIL)
        );

        verifyNoInteractions(vectorStoreService, noteRepository);
    }

    @Test
    void searchShouldReturnEmptyListWhenNoDocumentsFound() {
        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of());

        List<SemanticSearchResponse> results =
                semanticSearchService.search("java", 5, EMAIL);

        assertTrue(results.isEmpty());

        verifyNoInteractions(noteRepository);
    }

    @Test
    void searchShouldSkipDocumentsWithoutNoteIdMetadata() {
        Document document = new Document(
                "Result without note ID",
                Map.of("sourceType", "NOTE")
        );

        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of(document));

        List<SemanticSearchResponse> results =
                semanticSearchService.search("java", 5, EMAIL);

        assertTrue(results.isEmpty());

        verifyNoInteractions(noteRepository);
    }

    @Test
    void searchShouldSkipNotesNotFoundForCurrentUser() {
        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of(createDocument(NOTE_ID)));

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        List<SemanticSearchResponse> results =
                semanticSearchService.search("java", 5, EMAIL);

        assertTrue(results.isEmpty());
    }

    @Test
    void searchShouldReturnOnlyNotesFoundForCurrentUser() {
        Note note = createNote(NOTE_ID, "Java Notes", "Java backend");

        when(vectorStoreService.searchNotes("java", USER_ID, 5))
                .thenReturn(List.of(
                        createDocument(NOTE_ID),
                        createDocument(200L)
                ));

        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        when(noteRepository.findByIdAndUserEmail(200L, EMAIL))
                .thenReturn(Optional.empty());

        List<SemanticSearchResponse> results =
                semanticSearchService.search("java", 5, EMAIL);

        assertEquals(1, results.size());
        assertEquals(NOTE_ID, results.get(0).getNoteId());

        verify(noteRepository).findByIdAndUserEmail(NOTE_ID, EMAIL);
        verify(noteRepository).findByIdAndUserEmail(200L, EMAIL);
    }
}
