
package com.jeevan.smart_notes_api.security.jwt;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    private static final String USERNAME = "test@example.com";

    // 32-byte key, Base64 encoded (HS256-compatible)
    private static final String SECRET =
            Base64.getEncoder().encodeToString(
                    "01234567890123456789012345678901"
                            .getBytes()
            );

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn(USERNAME);
    }

    @Test
    void generateTokenShouldReturnValidToken() {
        String token = jwtService.generateToken(USERNAME);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(USERNAME, jwtService.extractUserName(token));
    }

    @Test
    void generateTokenShouldContainCorrectUsername() {
        String token = jwtService.generateToken(USERNAME);

        assertEquals(USERNAME, jwtService.extractUserName(token));
    }

    @Test
    void extractExpirationShouldReturnFutureDate() {
        String token = jwtService.generateToken(USERNAME);

        Date expiration = jwtService.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void validateTokenShouldReturnTrueForValidTokenAndMatchingUser() {
        String token = jwtService.generateToken(USERNAME);

        boolean result = jwtService.validateToken(token, userDetails);

        assertTrue(result);
    }

    @Test
    void validateTokenShouldReturnFalseForDifferentUsername() {
        String token = jwtService.generateToken(USERNAME);

        when(userDetails.getUsername()).thenReturn("another@example.com");

        boolean result = jwtService.validateToken(token, userDetails);

        assertFalse(result);
    }

    @Test
    void validateTokenShouldReturnFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);

        String token = jwtService.generateToken(USERNAME);

        boolean result = jwtService.validateToken(token, userDetails);

        assertFalse(result);
    }

    @Test
    void extractUserNameShouldFailForInvalidToken() {
        assertThrows(
                Exception.class,
                () -> jwtService.extractUserName("invalid.jwt.token")
        );
    }

    @Test
    void extractExpirationShouldFailForInvalidToken() {
        assertThrows(
                Exception.class,
                () -> jwtService.extractExpiration("invalid.jwt.token")
        );
    }

    @Test
    void extractUserNameShouldFailForTokenSignedWithDifferentSecret() {
        String differentSecret = Base64.getEncoder().encodeToString(
                "abcdefghijklmnopqrstuvwxyz123456".getBytes()
        );

        String token = Jwts.builder()
                .subject(USERNAME)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(
                        io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                                Base64.getDecoder().decode(differentSecret)
                        )
                )
                .compact();

        assertThrows(
                Exception.class,
                () -> jwtService.extractUserName(token)
        );
    }

    @Test
    void generateTokenShouldCreateDifferentTokensForDifferentUsers() {
        String firstToken = jwtService.generateToken("first@example.com");
        String secondToken = jwtService.generateToken("second@example.com");

        assertNotEquals(firstToken, secondToken);
        assertEquals("first@example.com", jwtService.extractUserName(firstToken));
        assertEquals("second@example.com", jwtService.extractUserName(secondToken));
    }
}
