
package com.jeevan.smart_notes_api.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public class OAuthExchangeRequest {

    @NotBlank(message = "OAuth code is required")
    private String code;

    public OAuthExchangeRequest() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
