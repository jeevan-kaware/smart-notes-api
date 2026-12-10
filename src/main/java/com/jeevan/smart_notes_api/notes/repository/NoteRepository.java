
package com.jeevan.smart_notes_api.notes.repository;

import com.jeevan.smart_notes_api.notes.entity.Note;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {

    // Find a note only if it belongs to the logged-in user
    Optional<Note> findByIdAndUserEmail(Long id, String email);

    // Find all notes of a user
    List<Note> findByUserEmail(String email);

    // Pagination
    Page<Note> findByUserEmail(
            String email,
            Pageable pageable
    );

    // Sorting
    List<Note> findByUserEmail(
            String email,
            Sort sort
    );

    // Database-level title search
    List<Note> findByUserEmailAndTitleContainingIgnoreCase(
            String email,
            String title
    );

    // Database-level search across title and content
    @Query("""
            SELECT n FROM Note n
            WHERE n.user.email = :email
            AND (
                LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    List<Note> searchNotes(
            @Param("email") String email,
            @Param("keyword") String keyword
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT n FROM Note n
    WHERE n.id = :noteId
    AND n.user.email = :email
    """)
    Optional<Note> findByIdAndUserEmailForUpdate(
            @Param("noteId") Long noteId,
            @Param("email") String email
    );
}
