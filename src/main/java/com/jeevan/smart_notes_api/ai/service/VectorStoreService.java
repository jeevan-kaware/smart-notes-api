
package com.jeevan.smart_notes_api.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VectorStoreService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public VectorStoreService(
            VectorStore vectorStore,
            JdbcTemplate jdbcTemplate
    ) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void storeNote(
            Long noteId,
            Long userId,
            String title,
            String content
    ) {
        String text = "Title: " + title + "\nContent: " + content;

        Document document = new Document(
                text,
                Map.of(
                        "noteId", noteId,
                        "userId", userId,
                        "title", title,
                        "sourceType", "NOTE"
                )
        );

        vectorStore.add(List.of(document));
    }

    public void replaceNote(
            Long noteId,
            Long userId,
            String title,
            String content
    ) {
        deleteNote(noteId, userId);
        storeNote(noteId, userId, title, content);
    }

    public void deleteNote(Long noteId, Long userId) {
        jdbcTemplate.update(
                """
                DELETE FROM vector_store
                WHERE metadata ->> 'noteId' = ?
                  AND metadata ->> 'userId' = ?
                """,
                noteId.toString(),
                userId.toString()
        );
    }

    public List<Document> searchNotes(
            String query,
            Long userId,
            int topK
    ) {
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .filterExpression("userId == " + userId)
                .build();

        return vectorStore.similaritySearch(request);
    }
}
