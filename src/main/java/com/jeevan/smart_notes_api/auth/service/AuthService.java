
package com.jeevan.smart_notes_api.auth.service;

import com.jeevan.smart_notes_api.auth.dto.request.LoginRequest;
import com.jeevan.smart_notes_api.auth.dto.request.RegisterRequest;
import com.jeevan.smart_notes_api.auth.dto.response.AuthResponse;
import com.jeevan.smart_notes_api.auth.entity.RefreshToken;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository repository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository repository,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {

        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole("ROLE_USER");

        return repository.save(user);
    }

    public AuthResponse verify(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        if (authentication.isAuthenticated()) {

            String accessToken =
                    jwtService.generateToken(request.getEmail());

            String refreshToken =
                    refreshTokenService
                            .createRefreshToken(request.getEmail())
                            .getToken();

            return new AuthResponse(
                    accessToken,
                    refreshToken
            );
        }

        throw new RuntimeException("Invalid login");
    }

    public AuthResponse refreshToken(String requestToken) {

        RefreshToken refreshToken =
                refreshTokenService.verifyRefreshToken(requestToken);

        String accessToken =
                jwtService.generateToken(refreshToken.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken.getToken()
        );
    }

    public String logout(String refreshToken) {

        refreshTokenService.deleteByToken(refreshToken);

        return "Logged out successfully";
    }
}
