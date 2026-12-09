package magenta.solvanapharma.security;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("admin@solvana.example");
        user.setPassword("encoded-password");
        user.setRole(Role.ADMIN);
        user.setStatus(UserStatus.ACTIVE);
    }

    @Test
    void shouldLoadUserByEmail() {
        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService
                .loadUserByUsername(user.getEmail());

        assertNotNull(result);
        assertEquals(user.getEmail(), result.getUsername());
        assertEquals(user.getPassword(), result.getPassword());
        assertTrue(result.isEnabled());

        verify(userRepository).findByEmail(user.getEmail());
    }

    @Test
    void shouldNormalizeEmailBeforeLookup() {
        when(userRepository.findByEmail("admin@solvana.example"))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService
                .loadUserByUsername("  ADMIN@SOLVANA.EXAMPLE  ");

        assertEquals("admin@solvana.example", result.getUsername());

        verify(userRepository)
                .findByEmail("admin@solvana.example");
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        String email = "unknown@solvana.example";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(email)
        );

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldLoadInactiveUserAsDisabled() {
        user.setStatus(UserStatus.INACTIVE);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService
                .loadUserByUsername(user.getEmail());

        assertFalse(result.isEnabled());
    }

    @Test
    void shouldLoadPendingUserAsDisabled() {
        user.setStatus(UserStatus.PENDING);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService
                .loadUserByUsername(user.getEmail());

        assertFalse(result.isEnabled());
    }
}