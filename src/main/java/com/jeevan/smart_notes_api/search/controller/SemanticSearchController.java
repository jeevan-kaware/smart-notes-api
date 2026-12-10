
package com.jeevan.smart_notes_api.search.controller;

import com.jeevan.smart_notes_api.search.dto.request.SemanticSearchRequest;
import com.jeevan.smart_notes_api.search.dto.response.SemanticSearchResponse;
import com.jeevan.smart_notes_api.search.service.SemanticSearchService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    public SemanticSearchController(
            SemanticSearchService semanticSearchService
    ) {
        this.semanticSearchService = semanticSearchService;
    }

    @PostMapping("/semantic")
    public ResponseEntity<List<SemanticSearchResponse>> semanticSearch(
            @Valid @RequestBody SemanticSearchRequest request,
            Authentication authentication
    ) {
        List<SemanticSearchResponse> results =
                semanticSearchService.search(
                        request.getQuery(),
                        request.getTopK(),
                        authentication.getName()
                );

        return ResponseEntity.ok(results);
    }
}
