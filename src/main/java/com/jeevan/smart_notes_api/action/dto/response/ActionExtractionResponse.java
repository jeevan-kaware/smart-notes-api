
package com.jeevan.smart_notes_api.action.dto.response;

import java.util.List;

public record ActionExtractionResponse(
        Long noteId,
        int extractedCount,
        int taskCount,
        int deadlineCount,
        int decisionCount,
        List<ActionResponse> actions
) {}
