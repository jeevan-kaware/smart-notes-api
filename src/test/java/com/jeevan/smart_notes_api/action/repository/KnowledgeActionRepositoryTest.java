
package com.jeevan.smart_notes_api.action.repository;

import com.jeevan.smart_notes_api.action.entity.ActionStatus;
import com.jeevan.smart_notes_api.action.entity.ActionType;
import com.jeevan.smart_notes_api.action.entity.KnowledgeAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class KnowledgeActionRepositoryTest {

    @Autowired
    private KnowledgeActionRepository knowledgeActionRepository;

    private KnowledgeAction action;

    @BeforeEach
    void setUp() {
        knowledgeActionRepository.deleteAll();

        action = createAction(
                101L,
                1L,
                ActionType.TASK,
                "Complete Java project",
                "Project completion task",
                "Source evidence from note",
                ActionStatus.PENDING
        );
    }

    private KnowledgeAction createAction(
            Long noteId,
            Long userId,
            ActionType actionType,
            String title,
            String description,
            String sourceEvidence,
            ActionStatus status
    ) {
        KnowledgeAction knowledgeAction = new KnowledgeAction();

        knowledgeAction.setNoteId(noteId);
        knowledgeAction.setUserId(userId);
        knowledgeAction.setActionType(actionType);
        knowledgeAction.setTitle(title);
        knowledgeAction.setDescription(description);
        knowledgeAction.setSourceEvidence(sourceEvidence);
        knowledgeAction.setStatus(status);
        knowledgeAction.setDueDate(LocalDate.now().plusDays(2));
        knowledgeAction.setConfidence(0.95);

        return knowledgeAction;
    }

    @Test
    void shouldSaveKnowledgeActionSuccessfully() {
        KnowledgeAction saved =
                knowledgeActionRepository.saveAndFlush(action);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNoteId()).isEqualTo(101L);
        assertThat(saved.getUserId()).isEqualTo(1L);
        assertThat(saved.getActionType()).isEqualTo(ActionType.TASK);
        assertThat(saved.getTitle()).isEqualTo("Complete Java project");
        assertThat(saved.getStatus()).isEqualTo(ActionStatus.PENDING);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldFindActionsByNoteIdAndUserId() {
        knowledgeActionRepository.saveAndFlush(action);

        List<KnowledgeAction> result =
                knowledgeActionRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 1L
                        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle())
                .isEqualTo("Complete Java project");
    }

    @Test
    void shouldNotReturnActionsForDifferentUser() {
        knowledgeActionRepository.saveAndFlush(action);

        List<KnowledgeAction> result =
                knowledgeActionRepository
                        .findByNoteIdAndUserIdOrderByCreatedAtDesc(
                                101L, 2L
                        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllActionsByUserId() {
        knowledgeActionRepository.saveAndFlush(action);

        KnowledgeAction secondAction = createAction(
                102L,
                1L,
                ActionType.DECISION,
                "Choose database",
                "Database selection",
                "Database decision evidence",
                ActionStatus.APPROVED
        );

        knowledgeActionRepository.saveAndFlush(secondAction);

        List<KnowledgeAction> result =
                knowledgeActionRepository
                        .findByUserIdOrderByCreatedAtDesc(1L);

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(KnowledgeAction::getUserId)
                .containsOnly(1L);
    }

    @Test
    void shouldNotReturnActionsBelongingToAnotherUser() {
        knowledgeActionRepository.saveAndFlush(action);

        KnowledgeAction anotherUserAction = createAction(
                102L,
                2L,
                ActionType.TASK,
                "Another user's task",
                "Another user description",
                "Another user evidence",
                ActionStatus.PENDING
        );

        knowledgeActionRepository.saveAndFlush(anotherUserAction);

        List<KnowledgeAction> result =
                knowledgeActionRepository
                        .findByUserIdOrderByCreatedAtDesc(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(1L);
    }

    @Test
    void shouldFindActionsByUserIdAndStatus() {
        knowledgeActionRepository.saveAndFlush(action);

        KnowledgeAction approvedAction = createAction(
                102L,
                1L,
                ActionType.DECISION,
                "Approve project plan",
                "Approved project plan",
                "Approval evidence",
                ActionStatus.APPROVED
        );

        knowledgeActionRepository.saveAndFlush(approvedAction);

        List<KnowledgeAction> result =
                knowledgeActionRepository
                        .findByUserIdAndStatusOrderByCreatedAtDesc(
                                1L, ActionStatus.PENDING
                        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus())
                .isEqualTo(ActionStatus.PENDING);
    }

    @Test
    void shouldFindActionByIdAndUserId() {
        KnowledgeAction saved =
                knowledgeActionRepository.saveAndFlush(action);

        Optional<KnowledgeAction> result =
                knowledgeActionRepository.findByIdAndUserId(
                        saved.getId(), 1L
                );

        assertThat(result).isPresent();
        assertThat(result.get().getTitle())
                .isEqualTo("Complete Java project");
    }

    @Test
    void shouldNotFindActionByIdForDifferentUser() {
        KnowledgeAction saved =
                knowledgeActionRepository.saveAndFlush(action);

        Optional<KnowledgeAction> result =
                knowledgeActionRepository.findByIdAndUserId(
                        saved.getId(), 2L
                );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenDuplicateActionExists() {
        knowledgeActionRepository.saveAndFlush(action);

        boolean exists =
                knowledgeActionRepository
                        .existsByNoteIdAndUserIdAndActionTypeAndTitleAndSourceEvidence(
                                101L,
                                1L,
                                ActionType.TASK,
                                "Complete Java project",
                                "Source evidence from note"
                        );

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenDuplicateActionDoesNotExist() {
        knowledgeActionRepository.saveAndFlush(action);

        boolean exists =
                knowledgeActionRepository
                        .existsByNoteIdAndUserIdAndActionTypeAndTitleAndSourceEvidence(
                                101L,
                                1L,
                                ActionType.TASK,
                                "Different task",
                                "Different evidence"
                        );

        assertThat(exists).isFalse();
    }
}
