
package com.jeevan.smart_notes_api.security.oauth2;

import com.jeevan.smart_notes_api.auth.entity.OAuthLoginCode;
import com.jeevan.smart_notes_api.auth.repository.OAuthLoginCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class OAuthCodeService {

    private static final long CODE_LIFETIME_SECONDS = 60;

    private final OAuthLoginCodeRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    public OAuthCodeService(OAuthLoginCodeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public String createCode(String email) {
        repository.deleteAllByExpiresAtBefore(Instant.now());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawCode = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        OAuthLoginCode entity = new OAuthLoginCode();
        entity.setCodeHash(hash(rawCode));
        entity.setEmail(email.trim().toLowerCase());
        entity.setExpiresAt(
                Instant.now().plusSeconds(CODE_LIFETIME_SECONDS)
        );

        repository.save(entity);

        return rawCode;
    }

    @Transactional
    public String consumeCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new IllegalArgumentException("OAuth code is required");
        }

        String codeHash = hash(rawCode);

        OAuthLoginCode stored = repository
                .findByCodeHashForUpdate(codeHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "OAuth code is invalid or already used"
                        )
                );

        if (!stored.getExpiresAt().isAfter(Instant.now())) {
            repository.delete(stored);
            throw new IllegalArgumentException("OAuth code has expired");
        }

        String email = stored.getEmail();

        // The row lock ensures only one exchange can consume this code.
        repository.delete(stored);

        return email;
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(result);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    exception
            );
        }
    }
}
