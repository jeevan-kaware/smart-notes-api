
package com.jeevan.smart_notes_api.auth.repository;

import com.jeevan.smart_notes_api.auth.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // Test 1: Successfully save a user
    @Test
    void shouldSaveUserSuccessfully() {

        User user = new User(
                null,
                "jeevan",
                "jeevan@example.com",
                "encodedPassword123",
                "ROLE_USER"
        );

        User savedUser = userRepository.saveAndFlush(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("jeevan");
        assertThat(savedUser.getEmail()).isEqualTo("jeevan@example.com");
        assertThat(savedUser.getRole()).isEqualTo("ROLE_USER");
    }

    // Test 2: Find user by email
    @Test
    void shouldFindUserByEmail() {

        User user = new User(
                null,
                "jeevan",
                "jeevan@example.com",
                "encodedPassword123",
                "ROLE_USER"
        );

        userRepository.saveAndFlush(user);

        Optional<User> result =
                userRepository.findByEmail("jeevan@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("jeevan");
        assertThat(result.get().getEmail())
                .isEqualTo("jeevan@example.com");
    }

    // Test 3: Return empty when email does not exist
    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {

        Optional<User> result =
                userRepository.findByEmail("missing@example.com");

        assertThat(result).isEmpty();
    }

    // Test 4: Prevent duplicate email
    @Test
    void shouldNotAllowDuplicateEmail() {

        User firstUser = new User(
                null,
                "jeevan",
                "jeevan@example.com",
                "password123",
                "ROLE_USER"
        );

        User secondUser = new User(
                null,
                "anotheruser",
                "jeevan@example.com",
                "password456",
                "ROLE_USER"
        );

        userRepository.saveAndFlush(firstUser);

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(secondUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    // Test 5: Prevent duplicate username
    @Test
    void shouldNotAllowDuplicateUsername() {

        User firstUser = new User(
                null,
                "jeevan",
                "jeevan@example.com",
                "password123",
                "ROLE_USER"
        );

        User secondUser = new User(
                null,
                "jeevan",
                "another@example.com",
                "password456",
                "ROLE_USER"
        );

        userRepository.saveAndFlush(firstUser);

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(secondUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
