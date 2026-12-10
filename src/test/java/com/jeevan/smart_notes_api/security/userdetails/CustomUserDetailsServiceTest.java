
package com.jeevan.smart_notes_api.security.userdetails;

import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private User user;

    @InjectMocks
    private CustomUserDetailsService service;

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "encodedPassword123";
    private static final String ROLE = "ROLE_USER";

    @BeforeEach
    void setUp() {
        lenient().when(user.getEmail()).thenReturn(EMAIL);
        lenient().when(user.getPassword()).thenReturn(PASSWORD);
        lenient().when(user.getRole()).thenReturn(ROLE);
    }

    @Test
    void loadUserByUsernameShouldReturnUserPrincipal() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername(EMAIL);

        assertNotNull(result);
        assertInstanceOf(UserPrincipal.class, result);
    }

    @Test
    void loadUserByUsernameShouldReturnCorrectUsername() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername(EMAIL);

        assertEquals(EMAIL, result.getUsername());
    }

    @Test
    void loadUserByUsernameShouldReturnCorrectPassword() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername(EMAIL);

        assertEquals(PASSWORD, result.getPassword());
    }

    @Test
    void loadUserByUsernameShouldReturnCorrectAuthority() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername(EMAIL);

        Collection<? extends GrantedAuthority> authorities =
                result.getAuthorities();

        assertEquals(1, authorities.size());
        assertEquals(ROLE, authorities.iterator().next().getAuthority());
    }

    @Test
    void loadUserByUsernameShouldThrowExceptionWhenUserNotFound() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername(EMAIL)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void userPrincipalAccountStatusMethodsShouldReturnTrue() {
        UserPrincipal principal = new UserPrincipal(user);

        assertTrue(principal.isAccountNonExpired());
        assertTrue(principal.isAccountNonLocked());
        assertTrue(principal.isCredentialsNonExpired());
        assertTrue(principal.isEnabled());
    }

    @Test
    void loadUserByUsernameShouldSearchUsingProvidedEmail() {
        when(repository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        service.loadUserByUsername(EMAIL);

        verify(repository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void loadUserByUsernameShouldNotReturnUserWhenEmailDoesNotExist() {
        String unknownEmail = "unknown@example.com";

        when(repository.findByEmail(unknownEmail))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername(unknownEmail)
        );

        verify(repository).findByEmail(unknownEmail);
    }
}
