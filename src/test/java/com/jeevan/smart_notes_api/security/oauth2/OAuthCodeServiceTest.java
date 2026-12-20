
package com.jeevan.smart_notes_api.security.oauth2;

import com.jeevan.smart_notes_api.auth.entity.OAuthLoginCode;
import com.jeevan.smart_notes_api.auth.repository.OAuthLoginCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OAuthCodeServiceTest {

    @Mock
    private OAuthLoginCodeRepository repository;

    private OAuthCodeService service;

    @BeforeEach
    void setUp() {
        service = new OAuthCodeService(repository);
    }

    @Test
    void createCode_ShouldGenerateSecureCodeAndSaveHashedEmail() {
        Instant before = Instant.now();

        String rawCode = service.createCode(" Test@Example.com ");

        Instant after = Instant.now();

        ArgumentCaptor<OAuthLoginCode> captor =
                ArgumentCaptor.forClass(OAuthLoginCode.class);

        verify(repository).deleteAllByExpiresAtBefore(any(Instant.class));
        verify(repository).save(captor.capture());

        OAuthLoginCode saved = captor.getValue();

        assertNotNull(rawCode);
        assertEquals(43, rawCode.length());
        assertTrue(rawCode.matches("[A-Za-z0-9_-]+"));

        assertEquals("test@example.com", saved.getEmail());

        assertNotEquals(rawCode, saved.getCodeHash());
        assertEquals(hash(rawCode), saved.getCodeHash());

        assertFalse(saved.getExpiresAt().isBefore(
                before.plusSeconds(60)));

        assertFalse(saved.getExpiresAt().isAfter(
                after.plusSeconds(60)));
    }

    @Test
    void createCode_ShouldGenerateDifferentCodes() {
        String firstCode = service.createCode("user@example.com");
        String secondCode = service.createCode("user@example.com");

        assertNotEquals(firstCode, secondCode);

        verify(repository, times(2)).save(any(OAuthLoginCode.class));
    }

    @Test
    void consumeCode_ShouldReturnEmailAndDeleteStoredCode() {
        String rawCode = "valid-test-code";

        OAuthLoginCode stored = new OAuthLoginCode();
        stored.setCodeHash(hash(rawCode));
        stored.setEmail("user@example.com");
        stored.setExpiresAt(Instant.now().plusSeconds(60));

        when(repository.findByCodeHashForUpdate(hash(rawCode)))
                .thenReturn(Optional.of(stored));

        String email = service.consumeCode(rawCode);

        assertEquals("user@example.com", email);

        verify(repository).findByCodeHashForUpdate(hash(rawCode));
        verify(repository).delete(stored);
    }

    @Test
    void consumeCode_ShouldRejectNullCode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.consumeCode(null)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void consumeCode_ShouldRejectBlankCode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.consumeCode("   ")
        );

        verifyNoInteractions(repository);
    }

    @Test
    void consumeCode_ShouldRejectInvalidOrAlreadyUsedCode() {
        String rawCode = "invalid-code";

        when(repository.findByCodeHashForUpdate(hash(rawCode)))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.consumeCode(rawCode)
        );

        assertEquals(
                "OAuth code is invalid or already used",
                exception.getMessage()
        );

        verify(repository, never()).delete(any(OAuthLoginCode.class));
    }

    @Test
    void consumeCode_ShouldDeleteAndRejectExpiredCode() {
        String rawCode = "expired-code";

        OAuthLoginCode stored = new OAuthLoginCode();
        stored.setCodeHash(hash(rawCode));
        stored.setEmail("user@example.com");
        stored.setExpiresAt(Instant.now().minusSeconds(10));

        when(repository.findByCodeHashForUpdate(hash(rawCode)))
                .thenReturn(Optional.of(stored));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.consumeCode(rawCode)
        );

        assertEquals("OAuth code has expired", exception.getMessage());

        verify(repository).delete(stored);
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] result = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(result);

        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
