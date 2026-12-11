
package com.jeevan.smart_notes_api.auth.repository;

import com.jeevan.smart_notes_api.auth.entity.OAuthLoginCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface OAuthLoginCodeRepository
        extends JpaRepository<OAuthLoginCode, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select c from OAuthLoginCode c
        where c.codeHash = :codeHash
        """)
    Optional<OAuthLoginCode> findByCodeHashForUpdate(
            @Param("codeHash") String codeHash
    );

    void deleteAllByExpiresAtBefore(Instant instant);
}
