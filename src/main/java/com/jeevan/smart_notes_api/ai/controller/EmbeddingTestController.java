
package com.jeevan.smart_notes_api.ai.controller;

import com.jeevan.smart_notes_api.ai.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/embeddings")
public class EmbeddingTestController {

    private final EmbeddingService embeddingService;

    public EmbeddingTestController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @GetMapping("/test")
    public Map<String, Object> testEmbedding(
            @RequestParam String text) {

        float[] embedding =
                embeddingService.generateEmbedding(text);

        return Map.of(
                "success", true,
                "dimensions", embedding.length,
                "preview", Arrays.copyOf(embedding, 5)
        );
    }
}
