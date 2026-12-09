package magenta.solvanapharma.security;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomUserDetailsTest {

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
    void shouldReturnUserId() {
        CustomUserDetails details = new CustomUserDetails(user);

        assertEquals(1L, details.getId());
    }

    @Test
    void shouldReturnEmailAsUsername() {
        CustomUserDetails details = new CustomUserDetails(user);

        assertEquals(user.getEmail(), details.getUsername());
    }

    @Test
    void shouldReturnEncodedPassword() {
        CustomUserDetails details = new CustomUserDetails(user);

        assertEquals(user.getPassword(), details.getPassword());
    }

    @Test
    void shouldReturnCorrectAuthority() {
        CustomUserDetails details = new CustomUserDetails(user);

        assertEquals(1, details.getAuthorities().size());

        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void shouldEnableActiveAccount() {
        CustomUserDetails details = new CustomUserDetails(user);

        assertTrue(details.isEnabled());
    }

    @Test
    void shouldDisableInactiveAccount() {
        user.setStatus(UserStatus.INACTIVE);

        CustomUserDetails details = new CustomUserDetails(user);

        assertFalse(details.isEnabled());
    }

    @Test
    void shouldDisablePendingAccount() {
        user.setStatus(UserStatus.PENDING);

        CustomUserDetails details = new CustomUserDetails(user);

        assertFalse(details.isEnabled());
    }

    @Test
    void shouldEraseCredentials() {
        CustomUserDetails details = new CustomUserDetails(user);

        details.eraseCredentials();

        assertNull(details.getPassword());
    }
}