
package com.jeevan.smart_notes_api.knowledge.repository;

import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeConflict;
import org.junit.jupiter.api.BeforeEach;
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
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class KnowledgeConflictRepositoryTest {

    @Autowired
    private KnowledgeConflictRepository knowledgeConflictRepository;

    private KnowledgeConflict conflict;

    @BeforeEach
    void setUp() {
        knowledgeConflictRepository.deleteAll();
        conflict = createConflict(
                101L,
                1L,
                1001L,
                1002L,
                "Java is easy to learn",
                "Java is difficult to learn",
                "Source evidence A",
                "Source evidence B",
                "LEARNING_DIFFICULTY",
                "The two claims express different opinions"
        );
    }

    private KnowledgeConflict createConflict(
            Long noteId,
            Long userId,
            Long claimAId,
            Long claimBId,
            String claimAText,
            String claimBText,
            String evidenceA,
            String evidenceB,
            String conflictType,
            String explanation
    ) {
        KnowledgeConflict knowledgeConflict =
                new KnowledgeConflict();

        knowledgeConflict.setNoteId(noteId);
        knowledgeConflict.setUserId(userId);
        knowledgeConflict.setClaimAId(claimAId);
        knowledgeConflict.setClaimBId(claimBId);
        knowledgeConflict.setClaimAText(claimAText);
        knowledgeConflict.setClaimBText(claimBText);
        knowledgeConflict.setEvidenceA(evidenceA);
        knowledgeConflict.setEvidenceB(evidenceB);
        knowledgeConflict.setConflictType(conflictType);
        knowledgeConflict.setExplanation(explanation);

        return knowledgeConflict;
    }

    @Test
    void shouldSaveKnowledgeConflictSuccessfully() {
        KnowledgeConflict saved =
                knowledgeConflictRepository.saveAndFlush(conflict);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNoteId()).isEqualTo(101L);
        assertThat(saved.getUserId()).isEqualTo(1L);
        assertThat(saved.getClaimAId()).isEqualTo(1001L);
        assertThat(saved.getClaimBId()).isEqualTo(1002L);
        assertThat(saved.getClaimAText())
                .isEqualTo("Java is easy to learn");
        assertThat(saved.getClaimBText())
                .isEqualTo("Java is difficult to learn");
        assertThat(saved.getEvidenceA()).isEqualTo("Source evidence A");
        assertThat(saved.getEvidenceB()).isEqualTo("Source evidence B");
        assertThat(saved.getConflictType())
                .isEqualTo("LEARNING_DIFFICULTY");
        assertThat(saved.getExplanation()).isNotBlank();
        assertThat(saved.getStatus()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindConflictsByNoteIdAndUserId() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        List<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 1L
                        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getClaimAId()).isEqualTo(1001L);
    }

    @Test
    void shouldReturnEmptyWhenNoteBelongsToDifferentUser() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        List<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 2L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldNotReturnConflictsForDifferentNote() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        List<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                999L, 1L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindConflictByIdNoteIdAndUserId() {
        KnowledgeConflict saved =
                knowledgeConflictRepository.saveAndFlush(conflict);

        Optional<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByIdAndNoteIdAndUserId(
                                saved.getId(),
                                101L,
                                1L
                        );

        assertThat(result).isPresent();
        assertThat(result.get().getClaimAId()).isEqualTo(1001L);
    }

    @Test
    void shouldNotFindConflictForDifferentUser() {
        KnowledgeConflict saved =
                knowledgeConflictRepository.saveAndFlush(conflict);

        Optional<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByIdAndNoteIdAndUserId(
                                saved.getId(),
                                101L,
                                2L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldNotFindConflictForDifferentNote() {
        KnowledgeConflict saved =
                knowledgeConflictRepository.saveAndFlush(conflict);

        Optional<KnowledgeConflict> result =
                knowledgeConflictRepository
                        .findByIdAndNoteIdAndUserId(
                                saved.getId(),
                                999L,
                                1L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenClaimPairExistsForUser() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        boolean exists =
                knowledgeConflictRepository
                        .existsByUserIdAndClaimAIdAndClaimBId(
                                1L, 1001L, 1002L
                        );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenClaimPairDoesNotExist() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        boolean exists =
                knowledgeConflictRepository
                        .existsByUserIdAndClaimAIdAndClaimBId(
                                1L, 2001L, 2002L
                        );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldNotFindClaimPairForDifferentUser() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        boolean exists =
                knowledgeConflictRepository
                        .existsByUserIdAndClaimAIdAndClaimBId(
                                2L, 1001L, 1002L
                        );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldNotAllowDuplicateClaimPairForSameUser() {
        knowledgeConflictRepository.saveAndFlush(conflict);

        KnowledgeConflict duplicate = createConflict(
                102L,
                1L,
                1001L,
                1002L,
                "Another claim A",
                "Another claim B",
                "Another evidence A",
                "Another evidence B",
                "ANOTHER_CONFLICT",
                "Duplicate claim pair"
        );

        assertThatThrownBy(
                () -> knowledgeConflictRepository.saveAndFlush(duplicate)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
