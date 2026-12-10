
package com.jeevan.smart_notes_api.notes.repository;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import com.jeevan.smart_notes_api.notes.entity.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class NoteRepositoryTest {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
        userRepository.deleteAll();

        user1 = userRepository.saveAndFlush(
                new User(null, "jeevan", "jeevan1@test.com", "test-password", "ROLE_USER")
        );

        user2 = userRepository.saveAndFlush(
                new User(null, "rahul", "rahul1@test.com", "test-password", "ROLE_USER")
        );
    }

    @Test
    void shouldSaveNoteSuccessfully() {
        Note note = createNote("Java Basics", "Java programming notes", user1);

        Note saved = noteRepository.saveAndFlush(note);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Java Basics");
        assertThat(saved.getContent()).isEqualTo("Java programming notes");
        assertThat(saved.getUser().getId()).isEqualTo(user1.getId());
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindNoteByIdAndUserEmail() {
        Note saved = noteRepository.saveAndFlush(
                createNote("Java Notes", "Java content", user1)
        );

        Optional<Note> result =
                noteRepository.findByIdAndUserEmail(saved.getId(), user1.getEmail());

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Java Notes");
    }

    @Test
    void shouldNotFindNoteWhenEmailDoesNotMatch() {
        Note saved = noteRepository.saveAndFlush(
                createNote("Java Notes", "Java content", user1)
        );

        Optional<Note> result =
                noteRepository.findByIdAndUserEmail(saved.getId(), user2.getEmail());

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllNotesByUserEmail() {
        noteRepository.saveAndFlush(createNote("Java", "Java content", user1));
        noteRepository.saveAndFlush(createNote("Spring Boot", "Spring content", user1));
        noteRepository.saveAndFlush(createNote("Python", "Python content", user2));

        List<Note> results = noteRepository.findByUserEmail(user1.getEmail());

        assertThat(results).hasSize(2);
        assertThat(results)
                .allMatch(note -> note.getUser().getEmail().equals(user1.getEmail()));
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoNotes() {
        List<Note> results =
                noteRepository.findByUserEmail("unknown@test.com");

        assertThat(results).isEmpty();
    }

    @Test
    void shouldReturnPaginatedNotesForUser() {
        noteRepository.saveAndFlush(createNote("Java", "Content 1", user1));
        noteRepository.saveAndFlush(createNote("Spring", "Content 2", user1));
        noteRepository.saveAndFlush(createNote("Hibernate", "Content 3", user1));
        noteRepository.saveAndFlush(createNote("Python", "Content 4", user2));

        Page<Note> page = noteRepository.findByUserEmail(
                user1.getEmail(),
                PageRequest.of(0, 2, Sort.by("title").ascending())
        );

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent())
                .allMatch(note -> note.getUser().getEmail().equals(user1.getEmail()));
    }

    @Test
    void shouldReturnNotesInRequestedSortOrder() {
        noteRepository.saveAndFlush(createNote("Zebra", "Content", user1));
        noteRepository.saveAndFlush(createNote("Apple", "Content", user1));
        noteRepository.saveAndFlush(createNote("Mango", "Content", user1));

        List<Note> results = noteRepository.findByUserEmail(
                user1.getEmail(),
                Sort.by(Sort.Direction.ASC, "title")
        );

        assertThat(results)
                .extracting(Note::getTitle)
                .containsExactly("Apple", "Mango", "Zebra");
    }

    @Test
    void shouldFindNotesByTitleIgnoringCase() {
        noteRepository.saveAndFlush(
                createNote("Java Spring Boot", "Content", user1)
        );
        noteRepository.saveAndFlush(
                createNote("Advanced Java", "Content", user1)
        );
        noteRepository.saveAndFlush(
                createNote("Python Basics", "Content", user2)
        );

        List<Note> results =
                noteRepository.findByUserEmailAndTitleContainingIgnoreCase(
                        user1.getEmail(), "JAVA"
                );

        assertThat(results).hasSize(2);
        assertThat(results)
                .allMatch(note -> note.getUser().getEmail().equals(user1.getEmail()));
    }

    @Test
    void shouldSearchNotesByTitleOrContent() {
        noteRepository.saveAndFlush(
                createNote("Java Guide", "Object oriented programming", user1)
        );
        noteRepository.saveAndFlush(
                createNote("Backend Guide", "Spring Boot and Java", user1)
        );
        noteRepository.saveAndFlush(
                createNote("Python Guide", "Python programming", user2)
        );

        List<Note> results =
                noteRepository.searchNotes(user1.getEmail(), "java");

        assertThat(results).hasSize(2);
        assertThat(results)
                .allMatch(note -> note.getUser().getEmail().equals(user1.getEmail()));
    }

    @Test
    void shouldReturnEmptyWhenSearchKeywordDoesNotMatch() {
        noteRepository.saveAndFlush(
                createNote("Java Guide", "Java content", user1)
        );

        List<Note> results =
                noteRepository.searchNotes(user1.getEmail(), "nonexistent");

        assertThat(results).isEmpty();
    }

    @Test
    void shouldFindNoteByIdAndUserEmailForUpdate() {
        Note saved = noteRepository.saveAndFlush(
                createNote("Lock Test", "Lock content", user1)
        );

        Optional<Note> result =
                noteRepository.findByIdAndUserEmailForUpdate(
                        saved.getId(), user1.getEmail()
                );

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
    }

    @Test
    void shouldNotFindNoteForUpdateWhenEmailDoesNotMatch() {
        Note saved = noteRepository.saveAndFlush(
                createNote("Lock Test", "Lock content", user1)
        );

        Optional<Note> result =
                noteRepository.findByIdAndUserEmailForUpdate(
                        saved.getId(), user2.getEmail()
                );

        assertThat(result).isEmpty();
    }

    private Note createNote(String title, String content, User user) {
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setUser(user);
        return note;
    }
}
