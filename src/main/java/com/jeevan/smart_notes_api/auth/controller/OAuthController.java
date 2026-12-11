
package com.jeevan.smart_notes_api.auth.controller;

import com.jeevan.smart_notes_api.auth.dto.request.OAuthExchangeRequest;
import com.jeevan.smart_notes_api.auth.dto.response.AuthResponse;
import com.jeevan.smart_notes_api.auth.service.AuthService;
import com.jeevan.smart_notes_api.security.oauth2.OAuthCodeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth/oauth")
public class OAuthController {

    private final OAuthCodeService codeService;
    private final AuthService authService;

    public OAuthController(
            OAuthCodeService codeService,
            AuthService authService) {
        this.codeService = codeService;
        this.authService = authService;
    }

    @PostMapping("/exchange")
    public AuthResponse exchange(
            @Valid @RequestBody OAuthExchangeRequest request) {

        try {
            String email = codeService.consumeCode(request.getCode());

            return authService.loginWithOAuth(email, null);

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "OAuth code is invalid or expired"
            );
        }
    }
}
