
package com.jeevan.smart_notes_api.notes.service;

import com.jeevan.smart_notes_api.ai.service.AiService;
import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.notes.dto.request.NoteRequest;
import com.jeevan.smart_notes_api.notes.dto.response.NoteResponse;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AiService aiService;

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private NoteVersionService noteVersionService;

    @InjectMocks
    private NoteService noteService;

    private User user;
    private Note note;
    private NoteRequest request;

    private static final String EMAIL = "test@example.com";
    private static final Long USER_ID = 10L;
    private static final Long NOTE_ID = 100L;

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

        request = new NoteRequest();
        request.setTitle("Java Notes");
        request.setContent("Java content");
    }

    // --------------------------------------------------
    // CREATE NOTE
    // --------------------------------------------------

    @Test
    void create_shouldSaveNoteAndReplaceVector() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(noteRepository.save(any(Note.class)))
                .thenAnswer(invocation -> {
                    Note saved = invocation.getArgument(0);
                    saved.setId(NOTE_ID);
                    return saved;
                });

        Note result = noteService.create(request, EMAIL);

        assertNotNull(result);
        assertEquals("Java Notes", result.getTitle());
        assertEquals("Java content", result.getContent());
        assertEquals(user, result.getUser());

        verify(noteRepository).save(any(Note.class));
        verify(vectorStoreService).replaceNote(
                NOTE_ID,
                USER_ID,
                "Java Notes",
                "Java content"
        );
    }

    @Test
    void create_shouldTrimTitleAndContent() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        NoteRequest trimmedRequest = new NoteRequest();
        trimmedRequest.setTitle("  Java Notes  ");
        trimmedRequest.setContent("  Java content  ");

        when(noteRepository.save(any(Note.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Note result = noteService.create(trimmedRequest, EMAIL);

        assertEquals("Java Notes", result.getTitle());
        assertEquals("Java content", result.getContent());
    }

    @Test
    void create_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.create(request, EMAIL)
        );

        verify(noteRepository, never()).save(any());
        verifyNoInteractions(vectorStoreService);
    }

    // --------------------------------------------------
    // GET ALL NOTES
    // --------------------------------------------------

    @Test
    void getAll_shouldReturnUserNotes() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.getAll(EMAIL);

        assertEquals(1, result.size());
        assertEquals(NOTE_ID, result.get(0).getId());
        assertEquals("Java Notes", result.get(0).getTitle());
        assertEquals("Java content", result.get(0).getContent());
    }

    @Test
    void getAll_shouldReturnEmptyListWhenNoNotesExist() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of());

        List<NoteResponse> result = noteService.getAll(EMAIL);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------
    // GET NOTE BY ID
    // --------------------------------------------------

    @Test
    void getById_shouldReturnOwnedNote() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        NoteResponse result = noteService.getById(NOTE_ID, EMAIL);

        assertEquals(NOTE_ID, result.getId());
        assertEquals("Java Notes", result.getTitle());
        assertEquals("Java content", result.getContent());
    }

    @Test
    void getById_shouldThrowWhenNoteDoesNotExistOrIsNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.getById(NOTE_ID, EMAIL)
        );
    }

    // --------------------------------------------------
    // UPDATE NOTE
    // --------------------------------------------------

    @Test
    void update_shouldUpdateNoteAndCreateSnapshot() {
        when(noteRepository.findByIdAndUserEmailForUpdate(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        NoteRequest updateRequest = new NoteRequest();
        updateRequest.setTitle("Updated Java");
        updateRequest.setContent("Updated content");

        when(noteRepository.save(note)).thenReturn(note);

        Note result = noteService.update(
                NOTE_ID,
                updateRequest,
                EMAIL
        );

        assertEquals("Updated Java", result.getTitle());
        assertEquals("Updated content", result.getContent());

        verify(noteVersionService).createSnapshot(note);
        verify(noteRepository).save(note);

        verify(vectorStoreService).replaceNote(
                NOTE_ID,
                USER_ID,
                "Updated Java",
                "Updated content"
        );
    }

    @Test
    void update_shouldTrimUpdatedValues() {
        when(noteRepository.findByIdAndUserEmailForUpdate(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        NoteRequest updateRequest = new NoteRequest();
        updateRequest.setTitle("  Updated Java  ");
        updateRequest.setContent("  Updated content  ");

        when(noteRepository.save(note)).thenReturn(note);

        Note result = noteService.update(
                NOTE_ID,
                updateRequest,
                EMAIL
        );

        assertEquals("Updated Java", result.getTitle());
        assertEquals("Updated content", result.getContent());
    }

    @Test
    void update_shouldNotCreateSnapshotWhenNothingChanged() {
        when(noteRepository.findByIdAndUserEmailForUpdate(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        NoteRequest sameRequest = new NoteRequest();
        sameRequest.setTitle("Java Notes");
        sameRequest.setContent("Java content");

        Note result = noteService.update(
                NOTE_ID,
                sameRequest,
                EMAIL
        );

        assertSame(note, result);

        verify(noteVersionService, never()).createSnapshot(any());
        verify(noteRepository, never()).save(any());
        verifyNoInteractions(vectorStoreService);
    }

    @Test
    void update_shouldCreateSnapshotWhenOnlyTitleChanges() {
        when(noteRepository.findByIdAndUserEmailForUpdate(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        NoteRequest updateRequest = new NoteRequest();
        updateRequest.setTitle("New Title");
        updateRequest.setContent("Java content");

        when(noteRepository.save(note)).thenReturn(note);

        noteService.update(NOTE_ID, updateRequest, EMAIL);

        verify(noteVersionService).createSnapshot(note);
        verify(vectorStoreService).replaceNote(
                NOTE_ID,
                USER_ID,
                "New Title",
                "Java content"
        );
    }

    @Test
    void update_shouldThrowWhenNoteNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmailForUpdate(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.update(NOTE_ID, request, EMAIL)
        );

        verify(noteVersionService, never()).createSnapshot(any());
        verify(noteRepository, never()).save(any());
    }

    // --------------------------------------------------
    // DELETE NOTE
    // --------------------------------------------------

    @Test
    void delete_shouldDeleteVectorAndNote() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        noteService.delete(NOTE_ID, EMAIL);

        verify(vectorStoreService).deleteNote(NOTE_ID, USER_ID);
        verify(noteRepository).delete(note);
    }

    @Test
    void delete_shouldThrowWhenNoteNotFoundOrNotOwned() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.delete(NOTE_ID, EMAIL)
        );

        verify(noteRepository, never()).delete(any());
        verifyNoInteractions(vectorStoreService);
    }

    // --------------------------------------------------
    // SEARCH BY TITLE
    // --------------------------------------------------

    @Test
    void search_shouldSearchByTrimmedTitle() {
        when(noteRepository
                .findByUserEmailAndTitleContainingIgnoreCase(
                        EMAIL,
                        "Java"
                ))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.search("  Java  ", EMAIL);

        assertEquals(1, result.size());

        verify(noteRepository)
                .findByUserEmailAndTitleContainingIgnoreCase(
                        EMAIL,
                        "Java"
                );
    }

    @Test
    void search_shouldReturnAllWhenTitleIsNull() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.search(null, EMAIL);

        assertEquals(1, result.size());
        verify(noteRepository).findByUserEmail(EMAIL);
    }

    @Test
    void search_shouldReturnAllWhenTitleIsBlank() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.search("   ", EMAIL);

        assertEquals(1, result.size());
        verify(noteRepository).findByUserEmail(EMAIL);
    }

    // --------------------------------------------------
    // PAGINATION
    // --------------------------------------------------

    @Test
    void getNotes_shouldReturnPaginatedNotes() {
        Page<Note> page = new PageImpl<>(List.of(note));

        when(noteRepository.findByUserEmail(
                eq(EMAIL),
                any(PageRequest.class)
        )).thenReturn(page);

        Page<NoteResponse> result = noteService.getNotes(
                0,
                10,
                EMAIL
        );

        assertEquals(1, result.getContent().size());
        assertEquals("Java Notes", result.getContent().get(0).getTitle());
    }

    @Test
    void getNotes_shouldRejectNegativePage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.getNotes(-1, 10, EMAIL)
        );

        verifyNoInteractions(noteRepository);
    }

    @Test
    void getNotes_shouldRejectZeroSize() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.getNotes(0, 0, EMAIL)
        );
    }

    @Test
    void getNotes_shouldRejectSizeAbove100() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.getNotes(0, 101, EMAIL)
        );
    }

    @Test
    void getNotes_shouldAcceptMaximumSize100() {
        when(noteRepository.findByUserEmail(
                eq(EMAIL),
                any(PageRequest.class)
        )).thenReturn(new PageImpl<>(List.of(note)));

        assertDoesNotThrow(
                () -> noteService.getNotes(0, 100, EMAIL)
        );
    }

    // --------------------------------------------------
    // SORT
    // --------------------------------------------------

    @Test
    void sort_shouldSortByAllowedField() {
        when(noteRepository.findByUserEmail(
                eq(EMAIL),
                any(Sort.class)
        )).thenReturn(List.of(note));

        List<NoteResponse> result = noteService.sort("title", EMAIL);

        assertEquals(1, result.size());
    }

    @Test
    void sort_shouldRejectInvalidField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.sort("password", EMAIL)
        );

        verifyNoInteractions(noteRepository);
    }

    @Test
    void sort_shouldRejectNullField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.sort(null, EMAIL)
        );
    }

    @Test
    void sort_shouldAcceptAllAllowedFields() {
        for (String field : List.of("id", "title", "createdAt")) {
            when(noteRepository.findByUserEmail(
                    eq(EMAIL),
                    any(Sort.class)
            )).thenReturn(List.of(note));

            assertDoesNotThrow(
                    () -> noteService.sort(field, EMAIL)
            );
        }
    }

    // --------------------------------------------------
    // PAGINATION + SORTING
    // --------------------------------------------------

    @Test
    void paginationSort_shouldReturnSortedPage() {
        when(noteRepository.findByUserEmail(
                eq(EMAIL),
                any(PageRequest.class)
        )).thenReturn(new PageImpl<>(List.of(note)));

        Page<NoteResponse> result = noteService.paginationSort(
                0,
                10,
                "title",
                EMAIL
        );

        assertEquals(1, result.getContent().size());
    }

    @Test
    void paginationSort_shouldRejectInvalidPage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.paginationSort(
                        -1, 10, "title", EMAIL
                )
        );
    }

    @Test
    void paginationSort_shouldRejectInvalidSortField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.paginationSort(
                        0, 10, "invalid", EMAIL
                )
        );
    }

    // --------------------------------------------------
    // FILTER
    // --------------------------------------------------

    @Test
    void filter_shouldSearchTitleAndContent() {
        when(noteRepository.searchNotes(EMAIL, "Java"))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.filter(
                "  Java  ",
                EMAIL
        );

        assertEquals(1, result.size());
        verify(noteRepository).searchNotes(EMAIL, "Java");
    }

    @Test
    void filter_shouldReturnAllWhenKeywordIsNull() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.filter(null, EMAIL);

        assertEquals(1, result.size());
        verify(noteRepository).findByUserEmail(EMAIL);
    }

    @Test
    void filter_shouldReturnAllWhenKeywordIsBlank() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.filter("  ", EMAIL);

        assertEquals(1, result.size());
    }

    // --------------------------------------------------
    // LATEST NOTES
    // --------------------------------------------------

    @Test
    void latestNotes_shouldReturnNotesInDescendingOrder() {
        when(noteRepository.findByUserEmail(
                eq(EMAIL),
                any(Sort.class)
        )).thenReturn(List.of(note));

        List<NoteResponse> result = noteService.latestNotes(EMAIL);

        assertEquals(1, result.size());
    }

    // --------------------------------------------------
    // MY NOTES
    // --------------------------------------------------

    @Test
    void myNotes_shouldReturnCurrentUserNotes() {
        when(noteRepository.findByUserEmail(EMAIL))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.myNotes(EMAIL);

        assertEquals(1, result.size());
        verify(noteRepository).findByUserEmail(EMAIL);
    }

    // --------------------------------------------------
    // PDF UPLOAD VALIDATION
    // --------------------------------------------------

    @Test
    void uploadAndSummarize_shouldRejectNullFile() {
        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(null, EMAIL)
        );
    }

    @Test
    void uploadAndSummarize_shouldRejectEmptyFile() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "notes.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(file, EMAIL)
        );
    }

    @Test
    void uploadAndSummarize_shouldRejectFileAbove10MB() {
        byte[] largeFile = new byte[10 * 1024 * 1024 + 1];

        MultipartFile file = new MockMultipartFile(
                "file",
                "notes.pdf",
                "application/pdf",
                largeFile
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(file, EMAIL)
        );
    }

    @Test
    void uploadAndSummarize_shouldRejectNonPdfFilename() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "%PDF-1.7".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(file, EMAIL)
        );
    }

    @Test
    void uploadAndSummarize_shouldRejectNullFilename() {
        MultipartFile file = new MockMultipartFile(
                "file",
                null,
                "application/pdf",
                "%PDF-1.7".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(file, EMAIL)
        );
    }

    @Test
    void uploadAndSummarize_shouldRejectInvalidPdfSignature() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "notes.pdf",
                "application/pdf",
                "NOTPDF".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> noteService.uploadAndSummarize(file, EMAIL)
        );
    }

    // --------------------------------------------------
    // GENERATE NOTE PDF
    // --------------------------------------------------

    @Test
    void generateNotePdf_shouldGeneratePdfForOwnedNote() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.of(note));

        byte[] result = noteService.generateNotePdf(NOTE_ID, EMAIL);

        assertNotNull(result);
        assertTrue(result.length > 0);

        String header = new String(result, 0, 5);
        assertEquals("%PDF-", header);
    }

    @Test
    void generateNotePdf_shouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(NOTE_ID, EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.generateNotePdf(NOTE_ID, EMAIL)
        );
    }
}
