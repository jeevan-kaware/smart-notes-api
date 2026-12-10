
package com.jeevan.smart_notes_api.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.embedding.EmbeddingModel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {

    @Mock
    private EmbeddingModel embeddingModel;

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        embeddingService = new EmbeddingService(embeddingModel);
    }

    @Test
    void generateEmbeddingShouldReturnEmbedding() {
        String text = "Java Spring Boot";
        float[] expectedEmbedding = {0.12f, 0.25f, 0.38f};

        when(embeddingModel.embed(text)).thenReturn(expectedEmbedding);

        float[] result = embeddingService.generateEmbedding(text);

        assertArrayEquals(expectedEmbedding, result);
        verify(embeddingModel).embed(text);
    }

    @Test
    void generateEmbeddingShouldRejectNullText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> embeddingService.generateEmbedding(null)
        );

        verifyNoInteractions(embeddingModel);
    }

    @Test
    void generateEmbeddingShouldRejectBlankText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> embeddingService.generateEmbedding("   ")
        );

        verifyNoInteractions(embeddingModel);
    }
}
