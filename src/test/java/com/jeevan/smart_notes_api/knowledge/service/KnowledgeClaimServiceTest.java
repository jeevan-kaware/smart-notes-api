
package com.jeevan.smart_notes_api.knowledge.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;

import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeClaimResponse;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;
import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeClaimRepository;

import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KnowledgeClaimServiceTest {

    @Mock private ChatClient.Builder chatClientBuilder;
    @Mock private ChatClient chatClient;
    @Mock private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock private ChatClient.CallResponseSpec callResponseSpec;

    @Mock private NoteRepository noteRepository;
    @Mock private KnowledgeClaimRepository claimRepository;
    @Mock private UserRepository userRepository;

    @Mock private Note note;
    @Mock private User user;

    private KnowledgeClaimService service;

    private final Long noteId = 10L;
    private final Long userId = 20L;
    private final String email = "jeevan@example.com";
    private final String content =
            "Java is a programming language. Spring Boot simplifies Java development.";

    @BeforeEach
    void setUp() {
        lenient().when(chatClientBuilder.build()).thenReturn(chatClient);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);

        service = new KnowledgeClaimService(
                chatClientBuilder,
                new ObjectMapper(),
                noteRepository,
                claimRepository,
                userRepository
        );

        lenient().when(note.getUser()).thenReturn(user);
        lenient().when(user.getId()).thenReturn(userId);
        lenient().when(note.getTitle()).thenReturn("Java Notes");
        lenient().when(note.getContent()).thenReturn(content);
    }

    private void mockOwnedNote() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.of(note));
    }

    private void mockAiResponse(String response) {
        when(callResponseSpec.content()).thenReturn(response);
    }

    @Test
    void extractClaimsShouldSaveValidClaim() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "TECHNOLOGY",
                      "confidence": 0.95
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals(1, result.size());
        assertEquals("Java is a programming language.",
                result.get(0).claimText());
        assertEquals("Java is a programming language.",
                result.get(0).sourceText());
        assertEquals("TECHNOLOGY", result.get(0).category());
        assertEquals(0, new BigDecimal("0.95")
                .compareTo(result.get(0).confidence()));

        verify(claimRepository).save(any(KnowledgeClaim.class));
    }

    @Test
    void extractClaimsShouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.extractClaims(noteId, email)
        );

        assertEquals("Note not found", exception.getMessage());
        verifyNoInteractions(claimRepository);
    }

    @Test
    void extractClaimsShouldReturnEmptyListWhenAiReturnsNoClaims() {
        mockOwnedNote();
        mockAiResponse("""
                {"claims":[]}
                """);

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertTrue(result.isEmpty());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldRejectEmptyAiResponse() {
        mockOwnedNote();
        mockAiResponse(" ");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.extractClaims(noteId, email)
        );

        assertEquals("AI returned an empty response", exception.getMessage());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldRejectInvalidJson() {
        mockOwnedNote();
        mockAiResponse("not-valid-json");

        assertThrows(
                IllegalStateException.class,
                () -> service.extractClaims(noteId, email)
        );

        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldRejectMissingClaimsArray() {
        mockOwnedNote();
        mockAiResponse("""
                {"data":[]}
                """);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.extractClaims(noteId, email)
        );

        assertTrue(exception.getMessage().contains(
                "Failed to process AI claim extraction response"
        ));
    }

    @Test
    void extractClaimsShouldIgnoreBlankClaimText() {
        mockOwnedNote();
        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": " ",
                      "sourceText": "Java is a programming language."
                    }
                  ]
                }
                """);

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertTrue(result.isEmpty());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldIgnoreBlankSourceText() {
        mockOwnedNote();
        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": " "
                    }
                  ]
                }
                """);

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertTrue(result.isEmpty());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldIgnoreEvidenceNotPresentInNote() {
        mockOwnedNote();
        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Python is a programming language.",
                      "sourceText": "Python is a programming language.",
                      "category": "TECHNOLOGY",
                      "confidence": 0.9
                    }
                  ]
                }
                """);

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertTrue(result.isEmpty());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldSkipDuplicateClaims() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "TECHNOLOGY",
                      "confidence": 0.9
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(true);

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertTrue(result.isEmpty());
        verify(claimRepository, never()).save(any());
    }

    @Test
    void extractClaimsShouldClampConfidenceAboveOne() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "TECHNOLOGY",
                      "confidence": 5.0
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals(1, result.size());
        assertEquals(0, BigDecimal.ONE.compareTo(
                result.get(0).confidence()
        ));
    }

    @Test
    void extractClaimsShouldClampNegativeConfidenceToZero() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "TECHNOLOGY",
                      "confidence": -2.0
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals(1, result.size());
        assertEquals(0, BigDecimal.ZERO.compareTo(
                result.get(0).confidence()
        ));
    }

    @Test
    void extractClaimsShouldUseDefaultConfidenceWhenMissing() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "TECHNOLOGY"
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals(1, result.size());
        assertEquals(0, new BigDecimal("0.5")
                .compareTo(result.get(0).confidence()));
    }

    @Test
    void extractClaimsShouldDefaultCategoryWhenMissing() {
        mockOwnedNote();

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "confidence": 0.8
                    }
                  ]
                }
                """);

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals("OTHER", result.get(0).category());
    }

    @Test
    void extractClaimsShouldLimitCategoryTo100Characters() {
        mockOwnedNote();

        String longCategory = "A".repeat(120);

        mockAiResponse("""
                {
                  "claims": [
                    {
                      "claimText": "Java is a programming language.",
                      "sourceText": "Java is a programming language.",
                      "category": "%s",
                      "confidence": 0.8
                    }
                  ]
                }
                """.formatted(longCategory));

        when(claimRepository
                .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                        noteId, userId, "Java is a programming language."
                )).thenReturn(false);

        when(claimRepository.save(any(KnowledgeClaim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeClaimResponse> result =
                service.extractClaims(noteId, email);

        assertEquals(100, result.get(0).category().length());
    }

    @Test
    void getNoteClaimsShouldReturnClaimsForOwnedNote() {
        mockOwnedNote();

        KnowledgeClaim claim = mock(KnowledgeClaim.class);

        when(claim.getId()).thenReturn(1L);
        when(claim.getNoteId()).thenReturn(noteId);
        when(claim.getClaimText()).thenReturn("Java is a programming language.");
        when(claim.getSourceText()).thenReturn("Java is a programming language.");
        when(claim.getCategory()).thenReturn("TECHNOLOGY");
        when(claim.getConfidence()).thenReturn(new BigDecimal("0.9"));
        when(claim.getCreatedAt()).thenReturn(LocalDateTime.now());

        when(claimRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of(claim));

        List<KnowledgeClaimResponse> result =
                service.getNoteClaims(noteId, email);

        assertEquals(1, result.size());
        assertEquals("TECHNOLOGY", result.get(0).category());

        verify(claimRepository)
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId);
    }

    @Test
    void getNoteClaimsShouldReturnEmptyListWhenNoClaimsExist() {
        mockOwnedNote();

        when(claimRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of());

        List<KnowledgeClaimResponse> result =
                service.getNoteClaims(noteId, email);

        assertTrue(result.isEmpty());
    }

    @Test
    void getNoteClaimsShouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getNoteClaims(noteId, email)
        );

        verifyNoInteractions(claimRepository);
    }

    @Test
    void getAllUserClaimsShouldReturnAllClaimsForUser() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        KnowledgeClaim claim = mock(KnowledgeClaim.class);

        when(claim.getId()).thenReturn(1L);
        when(claim.getNoteId()).thenReturn(noteId);
        when(claim.getClaimText()).thenReturn("Java is a programming language.");
        when(claim.getSourceText()).thenReturn("Java is a programming language.");
        when(claim.getCategory()).thenReturn("TECHNOLOGY");
        when(claim.getConfidence()).thenReturn(new BigDecimal("0.9"));
        when(claim.getCreatedAt()).thenReturn(LocalDateTime.now());

        when(claimRepository.findByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(claim));

        List<KnowledgeClaimResponse> result =
                service.getAllUserClaims(email);

        assertEquals(1, result.size());
        assertEquals("Java is a programming language.",
                result.get(0).claimText());

        verify(userRepository).findByEmail(email);
        verify(claimRepository).findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Test
    void getAllUserClaimsShouldReturnEmptyListWhenUserHasNoClaims() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(claimRepository.findByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of());

        List<KnowledgeClaimResponse> result =
                service.getAllUserClaims(email);

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllUserClaimsShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.getAllUserClaims(email)
        );

        assertEquals("User not found", exception.getMessage());
        verifyNoInteractions(claimRepository);
    }
}
