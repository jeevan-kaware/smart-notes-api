
package com.jeevan.smart_notes_api.search.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SemanticSearchRequest {

    @NotBlank(message = "Search query cannot be empty")
    @Size(max = 1000, message = "Query cannot exceed 1000 characters")
    private String query;

    @Min(value = 1, message = "Minimum result count is 1")
    @Max(value = 20, message = "Maximum result count is 20")
    private int topK = 5;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getTopK() {
        return topK;
    }

    public void setTopK(int topK) {
        this.topK = topK;
    }
}
