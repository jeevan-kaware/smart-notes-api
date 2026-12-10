
package com.jeevan.smart_notes_api.auth.service;

import com.jeevan.smart_notes_api.auth.entity.RefreshToken;
import com.jeevan.smart_notes_api.auth.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    private static final long SEVEN_DAYS =
            1000L * 60 * 60 * 24 * 7;

    @Mock
    private RefreshTokenRepository repository;

    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(repository);
    }

    // --------------------------------------------------
    // CREATE REFRESH TOKEN TESTS
    // --------------------------------------------------

    @Test
    void createRefreshTokenShouldCreateAndSaveNewToken() {
        String email = "jeevan@example.com";

        when(repository.findByEmail(email))
                .thenReturn(Optional.empty());

        when(repository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        long beforeCreation = System.currentTimeMillis();

        RefreshToken result =
                refreshTokenService.createRefreshToken(email);

        long afterCreation = System.currentTimeMillis();

        assertNotNull(result);
        assertEquals(email, result.getEmail());

        assertNotNull(result.getToken());
        assertFalse(result.getToken().isBlank());

        assertDoesNotThrow(
                () -> UUID.fromString(result.getToken())
        );

        assertNotNull(result.getExpiryDate());

        assertTrue(
                result.getExpiryDate().getTime()
                        >= beforeCreation + SEVEN_DAYS
        );

        assertTrue(
                result.getExpiryDate().getTime()
                        <= afterCreation + SEVEN_DAYS
        );

        verify(repository).findByEmail(email);
        verify(repository).save(result);
    }

    @Test
    void createRefreshTokenShouldUpdateExistingToken() {
        String email = "jeevan@example.com";

        RefreshToken existingToken = new RefreshToken(
                1L,
                "old-refresh-token",
                email,
                new Date(System.currentTimeMillis() + SEVEN_DAYS)
        );

        when(repository.findByEmail(email))
                .thenReturn(Optional.of(existingToken));

        when(repository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken result =
                refreshTokenService.createRefreshToken(email);

        assertSame(existingToken, result);
        assertEquals(email, result.getEmail());

        assertNotEquals("old-refresh-token", result.getToken());
        assertNotNull(result.getToken());

        assertDoesNotThrow(
                () -> UUID.fromString(result.getToken())
        );

        assertNotNull(result.getExpiryDate());

        verify(repository).findByEmail(email);
        verify(repository).save(existingToken);
    }

    @Test
    void createRefreshTokenShouldGenerateUniqueTokens() {
        String email = "jeevan@example.com";

        when(repository.findByEmail(email))
                .thenReturn(Optional.empty());

        when(repository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken firstToken =
                refreshTokenService.createRefreshToken(email);

        RefreshToken secondToken =
                refreshTokenService.createRefreshToken(email);

        assertNotEquals(
                firstToken.getToken(),
                secondToken.getToken()
        );

        verify(repository, times(2)).findByEmail(email);
        verify(repository, times(2)).save(any(RefreshToken.class));
    }

    // --------------------------------------------------
    // IS VALID TESTS
    // --------------------------------------------------

    @Test
    void isValidShouldReturnTrueForNonExpiredToken() {
        RefreshToken token = new RefreshToken(
                1L,
                "valid-token",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + 60000)
        );

        boolean result = refreshTokenService.isValid(token);

        assertTrue(result);
    }

    @Test
    void isValidShouldReturnFalseForNullToken() {
        boolean result = refreshTokenService.isValid(null);

        assertFalse(result);
    }

    @Test
    void isValidShouldReturnFalseWhenExpiryDateIsNull() {
        RefreshToken token = new RefreshToken(
                1L,
                "test-token",
                "jeevan@example.com",
                null
        );

        boolean result = refreshTokenService.isValid(token);

        assertFalse(result);
    }

    @Test
    void isValidShouldReturnFalseForExpiredToken() {
        RefreshToken token = new RefreshToken(
                1L,
                "expired-token",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() - 60000)
        );

        boolean result = refreshTokenService.isValid(token);

        assertFalse(result);
    }

    // --------------------------------------------------
    // DELETE REFRESH TOKEN TESTS
    // --------------------------------------------------

    @Test
    void deleteByTokenShouldDeleteTokenFromRepository() {
        String token = "refresh-token-123";

        refreshTokenService.deleteByToken(token);

        verify(repository).deleteByToken(token);
    }

    // --------------------------------------------------
    // VERIFY REFRESH TOKEN TESTS
    // --------------------------------------------------

    @Test
    void verifyRefreshTokenShouldReturnValidToken() {
        String tokenValue = "valid-refresh-token";

        RefreshToken token = new RefreshToken(
                1L,
                tokenValue,
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + SEVEN_DAYS)
        );

        when(repository.findByToken(tokenValue))
                .thenReturn(Optional.of(token));

        RefreshToken result =
                refreshTokenService.verifyRefreshToken(tokenValue);

        assertSame(token, result);
        assertEquals(tokenValue, result.getToken());

        verify(repository).findByToken(tokenValue);
        verify(repository, never()).delete(any(RefreshToken.class));
    }

    @Test
    void verifyRefreshTokenShouldThrowExceptionWhenTokenNotFound() {
        String tokenValue = "unknown-token";

        when(repository.findByToken(tokenValue))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> refreshTokenService.verifyRefreshToken(tokenValue)
        );

        assertEquals(
                "Refresh token not found",
                exception.getMessage()
        );

        verify(repository).findByToken(tokenValue);
        verify(repository, never()).delete(any(RefreshToken.class));
    }

    @Test
    void verifyRefreshTokenShouldDeleteExpiredTokenAndThrowException() {
        String tokenValue = "expired-refresh-token";

        RefreshToken expiredToken = new RefreshToken(
                1L,
                tokenValue,
                "jeevan@example.com",
                new Date(System.currentTimeMillis() - 60000)
        );

        when(repository.findByToken(tokenValue))
                .thenReturn(Optional.of(expiredToken));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> refreshTokenService.verifyRefreshToken(tokenValue)
        );

        assertEquals(
                "Refresh token expired",
                exception.getMessage()
        );

        verify(repository).findByToken(tokenValue);
        verify(repository).delete(expiredToken);
    }
}
