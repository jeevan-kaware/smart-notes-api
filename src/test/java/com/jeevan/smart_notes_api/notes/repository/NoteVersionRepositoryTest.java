
package com.jeevan.smart_notes_api.notes.repository;

import com.jeevan.smart_notes_api.notes.entity.NoteVersion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class NoteVersionRepositoryTest {

    @Autowired
    private NoteVersionRepository noteVersionRepository;

    @Test
    void shouldSaveNoteVersionSuccessfully() {
        NoteVersion version = createVersion(
                100L, 10L, 1, "First version", "Initial content"
        );

        NoteVersion saved = noteVersionRepository.saveAndFlush(version);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNoteId()).isEqualTo(100L);
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getVersionNumber()).isEqualTo(1);
        assertThat(saved.getTitle()).isEqualTo("First version");
        assertThat(saved.getContent()).isEqualTo("Initial content");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindVersionsByNoteIdAndUserIdInDescendingOrder() {
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 3, "Version 3", "Content 3")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 2, "Version 2", "Content 2")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 20L, 4, "Other user", "Other content")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(200L, 10L, 5, "Other note", "Other content")
        );

        List<NoteVersion> results =
                noteVersionRepository
                        .findByNoteIdAndUserIdOrderByVersionNumberDesc(100L, 10L);

        assertThat(results).hasSize(3);
        assertThat(results)
                .extracting(NoteVersion::getVersionNumber)
                .containsExactly(3, 2, 1);
    }

    @Test
    void shouldReturnEmptyListWhenNoVersionsBelongToUserAndNote() {
        List<NoteVersion> results =
                noteVersionRepository
                        .findByNoteIdAndUserIdOrderByVersionNumberDesc(999L, 10L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldFindTopVersionByNoteIdAndUserId() {
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 3, "Version 3", "Content 3")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 2, "Version 2", "Content 2")
        );

        Optional<NoteVersion> result =
                noteVersionRepository
                        .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(100L, 10L);

        assertThat(result).isPresent();
        assertThat(result.get().getVersionNumber()).isEqualTo(3);
        assertThat(result.get().getTitle()).isEqualTo("Version 3");
    }

    @Test
    void shouldReturnEmptyWhenNoTopVersionExists() {
        Optional<NoteVersion> result =
                noteVersionRepository
                        .findTopByNoteIdAndUserIdOrderByVersionNumberDesc(999L, 10L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindVersionByIdNoteIdAndUserId() {
        NoteVersion saved = noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );

        Optional<NoteVersion> result =
                noteVersionRepository.findByIdAndNoteIdAndUserId(
                        saved.getId(), 100L, 10L
                );

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Version 1");
    }

    @Test
    void shouldNotFindVersionWhenUserIdDoesNotMatch() {
        NoteVersion saved = noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );

        Optional<NoteVersion> result =
                noteVersionRepository.findByIdAndNoteIdAndUserId(
                        saved.getId(), 100L, 20L
                );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldNotFindVersionWhenNoteIdDoesNotMatch() {
        NoteVersion saved = noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );

        Optional<NoteVersion> result =
                noteVersionRepository.findByIdAndNoteIdAndUserId(
                        saved.getId(), 200L, 10L
                );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindVersionsForUpdateInDescendingOrder() {
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 3, "Version 3", "Content 3")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 2, "Version 2", "Content 2")
        );
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 20L, 4, "Other user", "Other content")
        );

        List<NoteVersion> results =
                noteVersionRepository.findVersionsForUpdate(100L, 10L);

        assertThat(results).hasSize(3);
        assertThat(results)
                .extracting(NoteVersion::getVersionNumber)
                .containsExactly(3, 2, 1);
    }

    @Test
    void shouldReturnEmptyListForUpdateWhenNoMatchingVersionsExist() {
        List<NoteVersion> results =
                noteVersionRepository.findVersionsForUpdate(999L, 10L);

        assertThat(results).isEmpty();
    }

    @Test
    void shouldEnforceUniqueNoteUserVersionNumber() {
        noteVersionRepository.saveAndFlush(
                createVersion(100L, 10L, 1, "Version 1", "Content 1")
        );

        assertThatThrownBy(() ->
                noteVersionRepository.saveAndFlush(
                        createVersion(100L, 10L, 1, "Duplicate", "Duplicate content")
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    private NoteVersion createVersion(
            Long noteId,
            Long userId,
            Integer versionNumber,
            String title,
            String content
    ) {
        NoteVersion version = new NoteVersion();
        version.setNoteId(noteId);
        version.setUserId(userId);
        version.setVersionNumber(versionNumber);
        version.setTitle(title);
        version.setContent(content);
        return version;
    }
}
