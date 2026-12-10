
package com.jeevan.smart_notes_api.action.dto.request;

import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActionReviewRequest(

        @NotNull
        ActionStatus status,

        @Size(max = 2000)
        String reviewNote

) {}
