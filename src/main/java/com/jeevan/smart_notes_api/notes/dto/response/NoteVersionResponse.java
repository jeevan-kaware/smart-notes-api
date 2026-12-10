
package com.jeevan.smart_notes_api.notes.dto.response;

import java.time.LocalDateTime;

public record NoteVersionResponse(
        Long versionId,
        Long noteId,
        Integer versionNumber,
        String title,
        String content,
        LocalDateTime createdAt
) {
}
