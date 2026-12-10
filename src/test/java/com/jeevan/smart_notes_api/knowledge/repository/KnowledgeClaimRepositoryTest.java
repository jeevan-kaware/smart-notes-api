
package com.jeevan.smart_notes_api.knowledge.repository;

import com.jeevan.smart_notes_api.knowledge.entity.KnowledgeClaim;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class KnowledgeClaimRepositoryTest {

    @Autowired
    private KnowledgeClaimRepository knowledgeClaimRepository;

    private KnowledgeClaim claim;

    @BeforeEach
    void setUp() {
        knowledgeClaimRepository.deleteAll();
        claim = createClaim(
                101L,
                1L,
                "Java is an object-oriented programming language",
                "Java supports object-oriented programming",
                "TECHNOLOGY",
                new BigDecimal("0.950")
        );
    }

    private KnowledgeClaim createClaim(
            Long noteId,
            Long userId,
            String claimText,
            String sourceText,
            String category,
            BigDecimal confidence
    ) {
        KnowledgeClaim knowledgeClaim = new KnowledgeClaim();
        knowledgeClaim.setNoteId(noteId);
        knowledgeClaim.setUserId(userId);
        knowledgeClaim.setClaimText(claimText);
        knowledgeClaim.setSourceText(sourceText);
        knowledgeClaim.setCategory(category);
        knowledgeClaim.setConfidence(confidence);
        return knowledgeClaim;
    }

    @Test
    void shouldSaveKnowledgeClaimSuccessfully() {
        KnowledgeClaim saved =
                knowledgeClaimRepository.saveAndFlush(claim);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNoteId()).isEqualTo(101L);
        assertThat(saved.getUserId()).isEqualTo(1L);
        assertThat(saved.getClaimText())
                .isEqualTo("Java is an object-oriented programming language");
        assertThat(saved.getSourceText())
                .isEqualTo("Java supports object-oriented programming");
        assertThat(saved.getCategory()).isEqualTo("TECHNOLOGY");
        assertThat(saved.getConfidence())
                .isEqualByComparingTo("0.950");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindClaimsByNoteIdAndUserId() {
        knowledgeClaimRepository.saveAndFlush(claim);

        List<KnowledgeClaim> result =
                knowledgeClaimRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 1L
                        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getClaimText())
                .isEqualTo(claim.getClaimText());
    }

    @Test
    void shouldReturnEmptyWhenNoteBelongsToDifferentUser() {
        knowledgeClaimRepository.saveAndFlush(claim);

        List<KnowledgeClaim> result =
                knowledgeClaimRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 2L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllClaimsByUserId() {
        knowledgeClaimRepository.saveAndFlush(claim);

        KnowledgeClaim secondClaim = createClaim(
                102L,
                1L,
                "Spring Boot simplifies Java development",
                "Spring Boot provides auto configuration",
                "FRAMEWORK",
                new BigDecimal("0.900")
        );

        knowledgeClaimRepository.saveAndFlush(secondClaim);

        List<KnowledgeClaim> result =
                knowledgeClaimRepository
                        .findByUserIdOrderByCreatedAtDesc(1L);

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(KnowledgeClaim::getUserId)
                .containsOnly(1L);
    }

    @Test
    void shouldNotReturnClaimsOfAnotherUser() {
        knowledgeClaimRepository.saveAndFlush(claim);

        KnowledgeClaim anotherUserClaim = createClaim(
                102L,
                2L,
                "Python is a programming language",
                "Python source evidence",
                "TECHNOLOGY",
                new BigDecimal("0.850")
        );

        knowledgeClaimRepository.saveAndFlush(anotherUserClaim);

        List<KnowledgeClaim> result =
                knowledgeClaimRepository
                        .findByUserIdOrderByCreatedAtDesc(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnTrueWhenClaimExistsIgnoringCase() {
        knowledgeClaimRepository.saveAndFlush(claim);

        boolean exists =
                knowledgeClaimRepository
                        .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                                101L,
                                1L,
                                "JAVA IS AN OBJECT-ORIENTED PROGRAMMING LANGUAGE"
                        );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenClaimDoesNotExist() {
        knowledgeClaimRepository.saveAndFlush(claim);

        boolean exists =
                knowledgeClaimRepository
                        .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                                101L,
                                1L,
                                "A completely different claim"
                        );

        assertThat(exists).isFalse();
    }

    @Test
    void shouldNotFindClaimForDifferentNoteOrUser() {
        knowledgeClaimRepository.saveAndFlush(claim);

        boolean wrongNote =
                knowledgeClaimRepository
                        .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                                999L,
                                1L,
                                claim.getClaimText()
                        );

        boolean wrongUser =
                knowledgeClaimRepository
                        .existsByNoteIdAndUserIdAndClaimTextIgnoreCase(
                                101L,
                                2L,
                                claim.getClaimText()
                        );

        assertThat(wrongNote).isFalse();
        assertThat(wrongUser).isFalse();
    }
}
