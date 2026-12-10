package com.jeevan.smart_notes_api.knowledge.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record KnowledgeClaimResponse(
        Long id,
        Long noteId,
        String claimText,
        String sourceText,
        String category,
        BigDecimal confidence,
        LocalDateTime createdAt
) {}