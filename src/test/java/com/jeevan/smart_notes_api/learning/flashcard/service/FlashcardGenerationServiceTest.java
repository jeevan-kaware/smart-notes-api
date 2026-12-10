
package com.jeevan.smart_notes_api.learning.flashcard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.learning.flashcard.entity.Flashcard;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardDifficulty;
import com.jeevan.smart_notes_api.learning.flashcard.entity.FlashcardStatus;
import com.jeevan.smart_notes_api.learning.flashcard.repository.FlashcardRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlashcardGenerationServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private FlashcardRepository flashcardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Note note;

    @Mock
    private User user;

    private ObjectMapper objectMapper;
    private FlashcardGenerationService service;

    private final Long noteId = 1L;
    private final Long userId = 10L;
    private final String email = "test@example.com";

    private final String noteContent =
            "Java is an object-oriented programming language. "
                    + "Spring Boot simplifies Java application development.";

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        lenient().when(chatClientBuilder.build()).thenReturn(chatClient);

        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);

        service = new FlashcardGenerationService(
                chatClientBuilder,
                objectMapper,
                noteRepository,
                flashcardRepository,
                userRepository
        );

        lenient().when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.of(note));

        lenient().when(note.getId()).thenReturn(noteId);
        lenient().when(note.getTitle()).thenReturn("Java Notes");
        lenient().when(note.getContent()).thenReturn(noteContent);
        lenient().when(note.getUser()).thenReturn(user);
        lenient().when(user.getId()).thenReturn(userId);
    }
    private String validAiResponse() {
        return """
                {
                  "flashcards": [
                    {
                      "question": "What is Java?",
                      "answer": "An object-oriented programming language.",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """;
    }

    private void mockAiResponse(String response) {
        when(callResponseSpec.content()).thenReturn(response);
    }

    private void mockOwnedFlashcard(Flashcard flashcard) {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);

        when(flashcardRepository.findByIdAndUserId(100L, userId))
                .thenReturn(Optional.of(flashcard));
    }

    // ------------------------------------------------
    // GENERATE FLASHCARDS
    // ------------------------------------------------

    @Test
    void generateFlashcards_shouldGenerateAndSaveValidCards() {

        mockAiResponse(validAiResponse());

        when(flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                noteId, userId,
                "Java is an object-oriented programming language."
        )).thenReturn(false);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertNotNull(response);
        assertEquals(noteId, response.noteId());
        assertEquals(10, response.requestedCount());
        assertEquals(1, response.generatedCount());
        assertEquals(1, response.flashcards().size());

        verify(flashcardRepository).saveAll(anyList());
    }

    @Test
    void generateFlashcards_shouldThrowWhenNoteDoesNotExist() {

        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );

        verifyNoInteractions(chatClient);
        verify(flashcardRepository, never()).saveAll(anyList());
    }

    @Test
    void generateFlashcards_shouldThrowWhenNoteContentIsNull() {

        when(note.getContent()).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );

        verifyNoInteractions(chatClient);
    }

    @Test
    void generateFlashcards_shouldThrowWhenNoteContentIsBlank() {

        when(note.getContent()).thenReturn("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );

        verifyNoInteractions(chatClient);
    }

    @Test
    void generateFlashcards_shouldThrowWhenAiResponseIsNull() {

        mockAiResponse(null);

        assertThrows(
                IllegalStateException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );

        verify(flashcardRepository, never()).saveAll(anyList());
    }

    @Test
    void generateFlashcards_shouldThrowWhenAiResponseIsBlank() {

        mockAiResponse("   ");

        assertThrows(
                IllegalStateException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );
    }

    @Test
    void generateFlashcards_shouldThrowWhenAiResponseHasInvalidJson() {

        mockAiResponse("This is not valid JSON");

        assertThrows(
                IllegalStateException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );
    }

    @Test
    void generateFlashcards_shouldThrowWhenFlashcardsArrayIsMissing() {

        mockAiResponse("""
                {
                  "questions": []
                }
                """);

        assertThrows(
                IllegalStateException.class,
                () -> service.generateFlashcards(noteId, email, null)
        );
    }

    @Test
    void generateFlashcards_shouldIgnoreEvidenceNotPresentInNote() {

        mockAiResponse("""
                {
                  "flashcards": [
                    {
                      "question": "What is Python?",
                      "answer": "A programming language.",
                      "sourceEvidence": "Python is a programming language.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(0, response.generatedCount());
        verify(flashcardRepository).saveAll(
                argThat(cards -> !cards.iterator().hasNext())
        );
    }

    @Test
    void generateFlashcards_shouldIgnoreDuplicateEvidence() {

        mockAiResponse(validAiResponse());

        when(flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                noteId, userId,
                "Java is an object-oriented programming language."
        )).thenReturn(true);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(0, response.generatedCount());
        verify(flashcardRepository).saveAll(
                argThat(cards -> !cards.iterator().hasNext())
        );
    }

    @Test
    void generateFlashcards_shouldIgnoreCardsWithBlankQuestion() {

        mockAiResponse("""
                {
                  "flashcards": [
                    {
                      "question": " ",
                      "answer": "Some answer",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(0, response.generatedCount());
    }

    @Test
    void generateFlashcards_shouldIgnoreCardsWithBlankAnswer() {

        mockAiResponse("""
                {
                  "flashcards": [
                    {
                      "question": "What is Java?",
                      "answer": " ",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(0, response.generatedCount());
    }

    @Test
    void generateFlashcards_shouldIgnoreCardsWithBlankEvidence() {

        mockAiResponse("""
                {
                  "flashcards": [
                    {
                      "question": "What is Java?",
                      "answer": "A programming language.",
                      "sourceEvidence": " ",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(0, response.generatedCount());
    }

    @Test
    void generateFlashcards_shouldHandleMarkdownCodeFence() {

        mockAiResponse("""
                ```json
                {
                  "flashcards": [
                    {
                      "question": "What is Java?",
                      "answer": "An object-oriented programming language.",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                ```
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(1, response.generatedCount());
    }

    @Test
    void generateFlashcards_shouldUseMediumDifficultyWhenDifficultyIsInvalid() {

        mockAiResponse("""
                {
                  "flashcards": [
                    {
                      "question": "What is Java?",
                      "answer": "An object-oriented programming language.",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "INVALID"
                    }
                  ]
                }
                """);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.generateFlashcards(noteId, email, null);

        assertEquals(FlashcardDifficulty.MEDIUM,
                response.flashcards().get(0).difficulty());
    }

    @Test
    void generateFlashcards_shouldStopAtRequestedCount() {

        String responseJson = """
                {
                  "flashcards": [
                    {
                      "question": "Question 1",
                      "answer": "Answer 1",
                      "sourceEvidence": "Java is an object-oriented programming language.",
                      "difficulty": "MEDIUM"
                    },
                    {
                      "question": "Question 2",
                      "answer": "Answer 2",
                      "sourceEvidence": "Spring Boot simplifies Java application development.",
                      "difficulty": "MEDIUM"
                    }
                  ]
                }
                """;

        mockAiResponse(responseJson);

        when(flashcardRepository.existsByNoteIdAndUserIdAndSourceEvidence(
                anyLong(), anyLong(), anyString()
        )).thenReturn(false);

        when(flashcardRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Default request count is 10, so both cards are allowed.
        var result = service.generateFlashcards(noteId, email, null);

        assertEquals(2, result.generatedCount());
    }

    // ------------------------------------------------
    // GET FLASHCARDS BY NOTE
    // ------------------------------------------------

    @Test
    void getFlashcardsByNote_shouldReturnFlashcards() {

        when(flashcardRepository.findByNoteIdAndUserIdOrderByCreatedAtDesc(
                noteId, userId
        )).thenReturn(List.of());

        var result = service.getFlashcardsByNote(noteId, email);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getFlashcardsByNote_shouldThrowWhenNoteDoesNotExist() {

        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getFlashcardsByNote(noteId, email)
        );

        verify(flashcardRepository, never())
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(anyLong(), anyLong());
    }

    // ------------------------------------------------
    // ARCHIVE FLASHCARD
    // ------------------------------------------------

    @Test
    void archiveFlashcard_shouldSetArchivedStatusAndSave() {

        Flashcard flashcard = mock(Flashcard.class);
        mockOwnedFlashcard(flashcard);

        when(flashcardRepository.save(flashcard)).thenReturn(flashcard);

        service.archiveFlashcard(100L, email);

        verify(flashcard).setStatus(FlashcardStatus.ARCHIVED);
        verify(flashcardRepository).save(flashcard);
    }

    // ------------------------------------------------
    // RESTORE FLASHCARD
    // ------------------------------------------------

    @Test
    void restoreFlashcard_shouldSetActiveStatusAndSave() {

        Flashcard flashcard = mock(Flashcard.class);
        mockOwnedFlashcard(flashcard);

        when(flashcardRepository.save(flashcard)).thenReturn(flashcard);

        service.restoreFlashcard(100L, email);

        verify(flashcard).setStatus(FlashcardStatus.ACTIVE);
        verify(flashcardRepository).save(flashcard);
    }

    // ------------------------------------------------
    // DELETE FLASHCARD
    // ------------------------------------------------

    @Test
    void deleteFlashcard_shouldDeleteOwnedFlashcard() {

        Flashcard flashcard = mock(Flashcard.class);
        mockOwnedFlashcard(flashcard);

        service.deleteFlashcard(100L, email);

        verify(flashcardRepository).delete(flashcard);
    }

    // ------------------------------------------------
    // OWNERSHIP AND ACCESS VALIDATION
    // ------------------------------------------------

    @Test
    void archiveFlashcard_shouldThrowWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.archiveFlashcard(100L, email)
        );

        verify(flashcardRepository, never()).save(any());
    }

    @Test
    void restoreFlashcard_shouldThrowWhenFlashcardIsNotOwned() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(flashcardRepository.findByIdAndUserId(100L, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.restoreFlashcard(100L, email)
        );

        verify(flashcardRepository, never()).save(any());
    }

    @Test
    void deleteFlashcard_shouldThrowWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteFlashcard(100L, email)
        );

        verify(flashcardRepository, never()).delete(any());
    }

    @Test
    void deleteFlashcard_shouldThrowWhenFlashcardIsNotOwned() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(flashcardRepository.findByIdAndUserId(100L, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteFlashcard(100L, email)
        );

        verify(flashcardRepository, never()).delete(any());
    }
}
