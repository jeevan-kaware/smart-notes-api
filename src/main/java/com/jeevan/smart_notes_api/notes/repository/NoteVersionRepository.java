
package com.jeevan.smart_notes_api.notes.repository;

import com.jeevan.smart_notes_api.notes.entity.NoteVersion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteVersionRepository
        extends JpaRepository<NoteVersion, Long> {

    List<NoteVersion> findByNoteIdAndUserIdOrderByVersionNumberDesc(
            Long noteId,
            Long userId
    );

    Optional<NoteVersion> findTopByNoteIdAndUserIdOrderByVersionNumberDesc(
            Long noteId,
            Long userId
    );

    Optional<NoteVersion> findByIdAndNoteIdAndUserId(
            Long id,
            Long noteId,
            Long userId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT v FROM NoteVersion v
    WHERE v.noteId = :noteId
    AND v.userId = :userId
    ORDER BY v.versionNumber DESC
    """)
    List<NoteVersion> findVersionsForUpdate(
            @Param("noteId") Long noteId,
            @Param("userId") Long userId
    );
}
