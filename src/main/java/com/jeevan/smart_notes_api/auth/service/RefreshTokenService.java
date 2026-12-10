
package com.jeevan.smart_notes_api.auth.service;

import com.jeevan.smart_notes_api.auth.entity.RefreshToken;
import com.jeevan.smart_notes_api.auth.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final long REFRESH_TOKEN_DURATION =
            1000L * 60 * 60 * 24 * 7;

    private final RefreshTokenRepository repository;

    public RefreshTokenService(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public RefreshToken createRefreshToken(String email) {

        RefreshToken token = repository.findByEmail(email)
                .orElseGet(RefreshToken::new);

        token.setEmail(email);
        token.setToken(UUID.randomUUID().toString());

        token.setExpiryDate(
                new Date(
                        System.currentTimeMillis()
                                + REFRESH_TOKEN_DURATION
                )
        );

        return repository.save(token);
    }

    public boolean isValid(RefreshToken token) {

        return token != null
                && token.getExpiryDate() != null
                && token.getExpiryDate().after(new Date());
    }

    @Transactional
    public void deleteByToken(String token) {
        repository.deleteByToken(token);
    }

    @Transactional
    public RefreshToken verifyRefreshToken(String token) {

        RefreshToken refreshToken = repository.findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Refresh token not found")
                );

        if (!isValid(refreshToken)) {

            repository.delete(refreshToken);

            throw new RuntimeException("Refresh token expired");
        }

        return refreshToken;
    }
}
