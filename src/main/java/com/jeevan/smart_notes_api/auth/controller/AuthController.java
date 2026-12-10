
package com.jeevan.smart_notes_api.auth.controller;

import com.jeevan.smart_notes_api.auth.dto.request.LoginRequest;
import com.jeevan.smart_notes_api.auth.dto.request.RefreshTokenRequest;
import com.jeevan.smart_notes_api.auth.dto.request.RegisterRequest;
import com.jeevan.smart_notes_api.auth.dto.response.AuthResponse;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public User register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.verify(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        return service.refreshToken(request.getRefreshToken());
    }

    @PostMapping("/logout")
    public String logout(@Valid @RequestBody RefreshTokenRequest request) {
        return service.logout(request.getRefreshToken());
    }
}
