
package com.jeevan.smart_notes_api.knowledge.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.jeevan.smart_notes_api.auth.entity.User;

import com.jeevan.smart_notes_api.knowledge.dto.request.ConflictReviewRequest;
import com.jeevan.smart_notes_api.knowledge.dto.response.KnowledgeConflictResponse;
import com.jeevan.smart_notes_api.knowledge.entity.ConflictStatus;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;
import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeConflict;
import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeClaimRepository;
import com.jeevan.smart_notes_api.knowledge.repository.KnowledgeConflictRepository;

import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ai.chat.client.ChatClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KnowledgeConflictServiceTest {

    @Mock private ChatClient.Builder chatClientBuilder;
    @Mock private ChatClient chatClient;
    @Mock private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock private ChatClient.CallResponseSpec callResponseSpec;

    @Mock private NoteRepository noteRepository;
    @Mock private KnowledgeClaimRepository claimRepository;
    @Mock private KnowledgeConflictRepository conflictRepository;

    @Mock private Note note;
    @Mock private User user;

    private KnowledgeConflictService service;

    private final Long noteId = 10L;
    private final Long userId = 20L;
    private final String email = "jeevan@example.com";

    private KnowledgeClaim claimA;
    private KnowledgeClaim claimB;

    @BeforeEach
    void setUp() {
        lenient().when(chatClientBuilder.build()).thenReturn(chatClient);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);

        service = new KnowledgeConflictService(
                chatClientBuilder,
                new ObjectMapper(),
                noteRepository,
                claimRepository,
                conflictRepository
        );

        lenient().when(note.getUser()).thenReturn(user);
        lenient().when(user.getId()).thenReturn(userId);

        claimA = createClaim(
                1L,
                "Java is used for backend development.",
                "Java is used for backend development."
        );

        claimB = createClaim(
                2L,
                "Java is not used for backend development.",
                "Java is not used for backend development."
        );
    }

    private KnowledgeClaim createClaim(
            Long id,
            String claimText,
            String sourceText
    ) {
        KnowledgeClaim claim = mock(KnowledgeClaim.class);

        lenient().when(claim.getId()).thenReturn(id);
        lenient().when(claim.getClaimText()).thenReturn(claimText);
        lenient().when(claim.getSourceText()).thenReturn(sourceText);

        return claim;
    }

    private void mockOwnedNote() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.of(note));
    }

    private void mockClaims(List<KnowledgeClaim> claims) {
        when(claimRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(claims);
    }

    private void mockAiResponse(String response) {
        when(callResponseSpec.content()).thenReturn(response);
    }

    @Test
    void detectConflictsShouldSaveValidConflict() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "These claims express opposite statements."
                    }
                  ]
                }
                """);

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(false);

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).claimAId());
        assertEquals(2L, result.get(0).claimBId());
        assertEquals("DIRECT_CONTRADICTION",
                result.get(0).conflictType());
        assertEquals(ConflictStatus.PENDING, result.get(0).status());

        verify(conflictRepository).save(any(KnowledgeConflict.class));
    }

    @Test
    void detectConflictsShouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.detectConflicts(noteId, email)
        );

        verifyNoInteractions(claimRepository, conflictRepository);
    }

    @Test
    void detectConflictsShouldReturnEmptyWhenThereAreNoClaims() {
        mockOwnedNote();
        mockClaims(List.of());

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verifyNoInteractions(chatClient);
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldReturnEmptyWhenOnlyOneClaimExists() {
        mockOwnedNote();
        mockClaims(List.of(claimA));

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verifyNoInteractions(chatClient);
    }

    @Test
    void detectConflictsShouldRejectEmptyAiResponse() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));
        mockAiResponse(" ");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.detectConflicts(noteId, email)
        );

        assertEquals("AI returned an empty conflict analysis",
                exception.getMessage());
    }

    @Test
    void detectConflictsShouldRejectInvalidJson() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));
        mockAiResponse("invalid-json");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.detectConflicts(noteId, email)
        );

        assertTrue(exception.getMessage().startsWith(
                "Conflict detection failed:"
        ));
    }

    @Test
    void detectConflictsShouldRejectMissingConflictsArray() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));
        mockAiResponse("""
                {"results":[]}
                """);

        assertThrows(
                IllegalStateException.class,
                () -> service.detectConflicts(noteId, email)
        );
    }

    @Test
    void detectConflictsShouldReturnEmptyWhenAiFindsNoConflicts() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));
        mockAiResponse("""
                {"conflicts":[]}
                """);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldIgnoreInvalidClaimIds() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": -1,
                      "claimBId": 2,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "Invalid claim ID."
                    }
                  ]
                }
                """);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldIgnoreSameClaimComparedWithItself() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 1,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "Same claim."
                    }
                  ]
                }
                """);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldIgnoreClaimIdsNotInCurrentNote() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 999,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "Unknown claim."
                    }
                  ]
                }
                """);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldSkipExistingConflict() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "These claims conflict."
                    }
                  ]
                }
                """);

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(true);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldNormalizeClaimPairOrder() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 2,
                      "claimBId": 1,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": "These claims conflict."
                    }
                  ]
                }
                """);

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(false);

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).claimAId());
        assertEquals(2L, result.get(0).claimBId());

        verify(conflictRepository)
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L);
    }

    @Test
    void detectConflictsShouldSkipBlankExplanation() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": "DIRECT_CONTRADICTION",
                      "explanation": " "
                    }
                  ]
                }
                """);

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(false);

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertTrue(result.isEmpty());
        verify(conflictRepository, never()).save(any());
    }

    @Test
    void detectConflictsShouldDefaultBlankConflictTypeToOther() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": " ",
                      "explanation": "Possible conflict."
                    }
                  ]
                }
                """);

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(false);

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertEquals("OTHER", result.get(0).conflictType());
    }

    @Test
    void detectConflictsShouldDefaultLongConflictTypeToOther() {
        mockOwnedNote();
        mockClaims(List.of(claimA, claimB));

        String longType = "A".repeat(101);

        mockAiResponse("""
                {
                  "conflicts": [
                    {
                      "claimAId": 1,
                      "claimBId": 2,
                      "conflictType": "%s",
                      "explanation": "Possible conflict."
                    }
                  ]
                }
                """.formatted(longType));

        when(conflictRepository
                .existsByUserIdAndClaimAIdAndClaimBId(userId, 1L, 2L))
                .thenReturn(false);

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<KnowledgeConflictResponse> result =
                service.detectConflicts(noteId, email);

        assertEquals("OTHER", result.get(0).conflictType());
    }

    @Test
    void getConflictsShouldReturnConflictsForOwnedNote() {
        mockOwnedNote();

        KnowledgeConflict conflict = mock(KnowledgeConflict.class);

        when(conflict.getId()).thenReturn(100L);
        when(conflict.getNoteId()).thenReturn(noteId);
        when(conflict.getClaimAId()).thenReturn(1L);
        when(conflict.getClaimBId()).thenReturn(2L);
        when(conflict.getClaimAText()).thenReturn("Claim A");
        when(conflict.getClaimBText()).thenReturn("Claim B");
        when(conflict.getEvidenceA()).thenReturn("Evidence A");
        when(conflict.getEvidenceB()).thenReturn("Evidence B");
        when(conflict.getConflictType()).thenReturn("DIRECT_CONTRADICTION");
        when(conflict.getExplanation()).thenReturn("Possible conflict.");
        when(conflict.getStatus()).thenReturn(ConflictStatus.PENDING);
        when(conflict.getReviewNote()).thenReturn(null);
        when(conflict.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(conflict.getReviewedAt()).thenReturn(null);

        when(conflictRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of(conflict));

        List<KnowledgeConflictResponse> result =
                service.getConflicts(noteId, email);

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).id());
        assertEquals(ConflictStatus.PENDING, result.get(0).status());
    }

    @Test
    void getConflictsShouldReturnEmptyListWhenNoConflictsExist() {
        mockOwnedNote();

        when(conflictRepository
                .findByNoteIdAndUserIdOrderByCreatedAtDesc(noteId, userId))
                .thenReturn(List.of());

        List<KnowledgeConflictResponse> result =
                service.getConflicts(noteId, email);

        assertTrue(result.isEmpty());
    }

    @Test
    void getConflictsShouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getConflicts(noteId, email)
        );

        verifyNoInteractions(conflictRepository);
    }

    @Test
    void reviewConflictShouldUpdateStatusAndReviewNote() {
        mockOwnedNote();

        KnowledgeConflict conflict = new KnowledgeConflict();
        conflict.setNoteId(noteId);
        conflict.setUserId(userId);
        conflict.setClaimAId(1L);
        conflict.setClaimBId(2L);
        conflict.setClaimAText("Claim A");
        conflict.setClaimBText("Claim B");
        conflict.setEvidenceA("Evidence A");
        conflict.setEvidenceB("Evidence B");
        conflict.setConflictType("DIRECT_CONTRADICTION");
        conflict.setExplanation("Possible conflict.");

        when(conflictRepository.findByIdAndNoteIdAndUserId(
                100L, noteId, userId
        )).thenReturn(Optional.of(conflict));

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.CONFIRMED,
                "I reviewed both claims."
        );

        KnowledgeConflictResponse result =
                service.reviewConflict(noteId, 100L, request, email);

        assertEquals(ConflictStatus.CONFIRMED, result.status());
        assertEquals("I reviewed both claims.", result.reviewNote());
        assertNotNull(result.reviewedAt());

        verify(conflictRepository).save(conflict);
    }

    @Test
    void reviewConflictShouldAllowDismissedStatus() {
        mockOwnedNote();

        KnowledgeConflict conflict = new KnowledgeConflict();
        conflict.setNoteId(noteId);
        conflict.setUserId(userId);

        when(conflictRepository.findByIdAndNoteIdAndUserId(
                100L, noteId, userId
        )).thenReturn(Optional.of(conflict));

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.DISMISSED,
                "These claims have different contexts."
        );

        KnowledgeConflictResponse result =
                service.reviewConflict(noteId, 100L, request, email);

        assertEquals(ConflictStatus.DISMISSED, result.status());
    }

    @Test
    void reviewConflictShouldAllowResolvedStatus() {
        mockOwnedNote();

        KnowledgeConflict conflict = new KnowledgeConflict();
        conflict.setNoteId(noteId);
        conflict.setUserId(userId);

        when(conflictRepository.findByIdAndNoteIdAndUserId(
                100L, noteId, userId
        )).thenReturn(Optional.of(conflict));

        when(conflictRepository.save(any(KnowledgeConflict.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.RESOLVED,
                "Conflict has been resolved."
        );

        KnowledgeConflictResponse result =
                service.reviewConflict(noteId, 100L, request, email);

        assertEquals(ConflictStatus.RESOLVED, result.status());
    }

    @Test
    void reviewConflictShouldRejectPendingStatus() {
        mockOwnedNote();

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.PENDING,
                "Still pending."
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.reviewConflict(noteId, 100L, request, email)
        );

        assertEquals(
                "Review status must be CONFIRMED, DISMISSED or RESOLVED",
                exception.getMessage()
        );

        verify(conflictRepository, never()).save(any());
    }

    @Test
    void reviewConflictShouldThrowWhenNoteNotFound() {
        when(noteRepository.findByIdAndUserEmail(noteId, email))
                .thenReturn(Optional.empty());

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.CONFIRMED,
                "Reviewed."
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reviewConflict(noteId, 100L, request, email)
        );

        verifyNoInteractions(conflictRepository);
    }

    @Test
    void reviewConflictShouldThrowWhenConflictNotFound() {
        mockOwnedNote();

        when(conflictRepository.findByIdAndNoteIdAndUserId(
                100L, noteId, userId
        )).thenReturn(Optional.empty());

        ConflictReviewRequest request = new ConflictReviewRequest(
                ConflictStatus.CONFIRMED,
                "Reviewed."
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.reviewConflict(noteId, 100L, request, email)
        );

        assertEquals("Conflict not found", exception.getMessage());
        verify(conflictRepository, never()).save(any());
    }
}
