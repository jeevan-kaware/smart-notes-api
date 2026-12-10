package com.jeevan.smart_notes_api.knowledge.dto.request;

import com.jeevan.smart_notes_api.knowledge.entity.ConflictStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConflictReviewRequest(

        @NotNull
        ConflictStatus status,

        @Size(max = 2000)
        String reviewNote

) {}