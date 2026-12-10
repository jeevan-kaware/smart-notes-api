
package com.jeevan.smart_notes_api.auth.service;

import com.jeevan.smart_notes_api.auth.dto.request.LoginRequest;
import com.jeevan.smart_notes_api.auth.dto.request.RegisterRequest;
import com.jeevan.smart_notes_api.auth.dto.response.AuthResponse;
import com.jeevan.smart_notes_api.auth.entity.RefreshToken;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.security.jwt.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                authenticationManager,
                jwtService,
                refreshTokenService,
                passwordEncoder
        );

        registerRequest = new RegisterRequest();
        registerRequest.setUsername("Jeevan");
        registerRequest.setEmail("jeevan@example.com");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("jeevan@example.com");
        loginRequest.setPassword("password123");
    }

    // --------------------------------------------------
    // REGISTER TESTS
    // --------------------------------------------------

    @Test
    void registerShouldCreateUserSuccessfully() {

        when(userRepository.findByEmail("jeevan@example.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authService.register(registerRequest);

        assertNotNull(result);
        assertEquals("Jeevan", result.getUsername());
        assertEquals("jeevan@example.com", result.getEmail());
        assertEquals("encoded-password", result.getPassword());
        assertEquals("ROLE_USER", result.getRole());

        verify(userRepository).findByEmail("jeevan@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldThrowExceptionWhenEmailAlreadyExists() {

        User existingUser = new User(
                1L,
                "Existing User",
                "jeevan@example.com",
                "encoded-password",
                "ROLE_USER"
        );

        when(userRepository.findByEmail("jeevan@example.com"))
                .thenReturn(Optional.of(existingUser));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register(registerRequest)
        );

        assertEquals("Email already exists", exception.getMessage());

        verify(userRepository).findByEmail("jeevan@example.com");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    // --------------------------------------------------
    // LOGIN / VERIFY TESTS
    // --------------------------------------------------

    @Test
    void verifyShouldReturnAuthResponseForSuccessfulAuthentication() {

        RefreshToken refreshToken = new RefreshToken(
                1L,
                "refresh-token-123",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + 60000)
        );

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.isAuthenticated()).thenReturn(true);

        when(jwtService.generateToken("jeevan@example.com"))
                .thenReturn("access-token-123");

        when(refreshTokenService.createRefreshToken("jeevan@example.com"))
                .thenReturn(refreshToken);

        AuthResponse result = authService.verify(loginRequest);

        assertNotNull(result);
        assertEquals("access-token-123", result.getAccessToken());
        assertEquals("refresh-token-123", result.getRefreshToken());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(jwtService).generateToken("jeevan@example.com");

        verify(refreshTokenService)
                .createRefreshToken("jeevan@example.com");
    }

    @Test
    void verifyShouldThrowExceptionWhenAuthenticationIsFalse() {

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.isAuthenticated()).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.verify(loginRequest)
        );

        assertEquals("Invalid login", exception.getMessage());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void verifyShouldPropagateAuthenticationException() {

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new RuntimeException("Bad credentials")
        );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.verify(loginRequest)
        );

        assertEquals("Bad credentials", exception.getMessage());

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    // --------------------------------------------------
    // REFRESH TOKEN TESTS
    // --------------------------------------------------

    @Test
    void refreshTokenShouldReturnNewAccessToken() {

        RefreshToken refreshToken = new RefreshToken(
                1L,
                "refresh-token-123",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + 60000)
        );

        when(refreshTokenService.verifyRefreshToken("refresh-token-123"))
                .thenReturn(refreshToken);

        when(jwtService.generateToken("jeevan@example.com"))
                .thenReturn("new-access-token");

        AuthResponse result =
                authService.refreshToken("refresh-token-123");

        assertNotNull(result);
        assertEquals("new-access-token", result.getAccessToken());
        assertEquals("refresh-token-123", result.getRefreshToken());

        verify(refreshTokenService)
                .verifyRefreshToken("refresh-token-123");

        verify(jwtService).generateToken("jeevan@example.com");
    }

    @Test
    void refreshTokenShouldPropagateExceptionForInvalidRefreshToken() {

        when(refreshTokenService.verifyRefreshToken("invalid-token"))
                .thenThrow(
                        new RuntimeException("Refresh token not found")
                );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.refreshToken("invalid-token")
        );

        assertEquals(
                "Refresh token not found",
                exception.getMessage()
        );

        verify(refreshTokenService)
                .verifyRefreshToken("invalid-token");

        verifyNoInteractions(jwtService);
    }

    // --------------------------------------------------
    // LOGOUT TESTS
    // --------------------------------------------------

    @Test
    void logoutShouldDeleteRefreshTokenAndReturnSuccessMessage() {

        String refreshToken = "refresh-token-123";

        String result = authService.logout(refreshToken);

        assertEquals("Logged out successfully", result);

        verify(refreshTokenService).deleteByToken(refreshToken);
    }

    @Test
    void logoutShouldPropagateExceptionWhenTokenDeletionFails() {

        String refreshToken = "refresh-token-123";

        doThrow(new RuntimeException("Token deletion failed"))
                .when(refreshTokenService)
                .deleteByToken(refreshToken);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.logout(refreshToken)
        );

        assertEquals(
                "Token deletion failed",
                exception.getMessage()
        );

        verify(refreshTokenService).deleteByToken(refreshToken);
    }
}
