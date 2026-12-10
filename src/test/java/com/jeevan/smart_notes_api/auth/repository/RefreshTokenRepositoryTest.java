
package com.jeevan.smart_notes_api.auth.repository;

import com.jeevan.smart_notes_api.auth.entity.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();

        refreshToken = new RefreshToken(
                null,
                "test-refresh-token",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + 3600000)
        );
    }

    @Test
    void shouldSaveRefreshTokenSuccessfully() {
        RefreshToken saved = refreshTokenRepository.saveAndFlush(refreshToken);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getToken()).isEqualTo("test-refresh-token");
        assertThat(saved.getEmail()).isEqualTo("jeevan@example.com");
        assertThat(saved.getExpiryDate()).isNotNull();
    }

    @Test
    void shouldFindRefreshTokenByToken() {
        refreshTokenRepository.saveAndFlush(refreshToken);

        Optional<RefreshToken> result =
                refreshTokenRepository.findByToken("test-refresh-token");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("jeevan@example.com");
    }

    @Test
    void shouldReturnEmptyWhenTokenDoesNotExist() {
        Optional<RefreshToken> result =
                refreshTokenRepository.findByToken("unknown-token");

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindRefreshTokenByEmail() {
        refreshTokenRepository.saveAndFlush(refreshToken);

        Optional<RefreshToken> result =
                refreshTokenRepository.findByEmail("jeevan@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getToken()).isEqualTo("test-refresh-token");
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        Optional<RefreshToken> result =
                refreshTokenRepository.findByEmail("unknown@example.com");

        assertThat(result).isEmpty();
    }

    @Test
    void shouldDeleteRefreshTokenByToken() {
        refreshTokenRepository.saveAndFlush(refreshToken);

        refreshTokenRepository.deleteByToken("test-refresh-token");
        refreshTokenRepository.flush();

        assertThat(
                refreshTokenRepository.findByToken("test-refresh-token")
        ).isEmpty();
    }

    @Test
    void shouldNotAllowDuplicateToken() {
        refreshTokenRepository.saveAndFlush(refreshToken);

        RefreshToken duplicate = new RefreshToken(
                null,
                "test-refresh-token",
                "another@example.com",
                new Date(System.currentTimeMillis() + 3600000)
        );

        assertThatThrownBy(
                () -> refreshTokenRepository.saveAndFlush(duplicate)
        ).isInstanceOf(Exception.class);
    }

    @Test
    void shouldNotAllowDuplicateEmail() {
        refreshTokenRepository.saveAndFlush(refreshToken);

        RefreshToken duplicate = new RefreshToken(
                null,
                "another-refresh-token",
                "jeevan@example.com",
                new Date(System.currentTimeMillis() + 3600000)
        );

        assertThatThrownBy(
                () -> refreshTokenRepository.saveAndFlush(duplicate)
        ).isInstanceOf(Exception.class);
    }
}
