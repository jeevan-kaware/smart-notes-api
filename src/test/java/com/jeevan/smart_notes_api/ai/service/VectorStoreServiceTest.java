
package com.jeevan.smart_notes_api.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VectorStoreServiceTest {

    @Mock
    private VectorStore vectorStore;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private VectorStoreService vectorStoreService;

    private Long noteId;
    private Long userId;

    @BeforeEach
    void setUp() {
        vectorStoreService = new VectorStoreService(
                vectorStore,
                jdbcTemplate
        );

        noteId = 101L;
        userId = 201L;
    }

    @Test
    void storeNoteShouldCreateDocumentWithCorrectContentAndMetadata() {
        String title = "Java Basics";
        String content = "Java is an object-oriented programming language.";

        vectorStoreService.storeNote(noteId, userId, title, content);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Document>> captor =
                ArgumentCaptor.forClass((Class) List.class);

        verify(vectorStore).add(captor.capture());

        List<Document> documents = captor.getValue();

        assertEquals(1, documents.size());

        Document document = documents.get(0);

        assertEquals(
                "Title: " + title + "\nContent: " + content,
                document.getText()
        );

        Map<String, Object> metadata = document.getMetadata();

        assertEquals(noteId, metadata.get("noteId"));
        assertEquals(userId, metadata.get("userId"));
        assertEquals(title, metadata.get("title"));
        assertEquals("NOTE", metadata.get("sourceType"));
    }

    @Test
    void replaceNoteShouldDeleteOldDocumentAndStoreNewDocument() {
        String title = "Updated Java Notes";
        String content = "Updated Java content";

        vectorStoreService.replaceNote(
                noteId,
                userId,
                title,
                content
        );

        InOrder inOrder = inOrder(jdbcTemplate, vectorStore);

        inOrder.verify(jdbcTemplate).update(
                contains("DELETE FROM vector_store"),
                eq(noteId.toString()),
                eq(userId.toString())
        );

        inOrder.verify(vectorStore).add(anyList());
    }

    @Test
    void deleteNoteShouldDeleteOnlyMatchingNoteAndUser() {
        vectorStoreService.deleteNote(noteId, userId);

        verify(jdbcTemplate).update(
                contains("DELETE FROM vector_store"),
                eq(noteId.toString()),
                eq(userId.toString())
        );

        verifyNoInteractions(vectorStore);
    }

    @Test
    void searchNotesShouldReturnMatchingDocuments() {
        String query = "Java programming";

        Document document = new Document("Java programming notes");

        List<Document> expectedDocuments = List.of(document);

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(expectedDocuments);

        List<Document> result = vectorStoreService.searchNotes(
                query,
                userId,
                5
        );

        assertEquals(expectedDocuments, result);

        verify(vectorStore).similaritySearch(
                any(SearchRequest.class)
        );
    }

    @Test
    void searchNotesShouldReturnEmptyListWhenNoDocumentsFound() {
        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of());

        List<Document> result = vectorStoreService.searchNotes(
                "Unknown topic",
                userId,
                5
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
