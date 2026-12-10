
package com.jeevan.smart_notes_api.search.dto.response;

public class SemanticSearchResponse {

    private Long noteId;
    private String title;
    private String content;

    public SemanticSearchResponse() {
    }

    public SemanticSearchResponse(
            Long noteId,
            String title,
            String content
    ) {
        this.noteId = noteId;
        this.title = title;
        this.content = content;
    }

    public Long getNoteId() {
        return noteId;
    }

    public void setNoteId(Long noteId) {
        this.noteId = noteId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
