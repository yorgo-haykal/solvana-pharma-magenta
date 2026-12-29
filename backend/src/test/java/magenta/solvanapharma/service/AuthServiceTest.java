package magenta.solvanapharma.service;

import magenta.solvanapharma.dto.auth.LoginRequest;
import magenta.solvanapharma.dto.user.UserResponse;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.mapper.UserMapper;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;
import magenta.solvanapharma.security.CustomUserDetails;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthService authService;

    private User user;
    private LoginRequest loginRequest;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("admin@solvana.example");
        user.setPassword("encoded-password");
        user.setRole(Role.ADMIN);
        user.setStatus(UserStatus.ACTIVE);

        loginRequest = new LoginRequest();
        loginRequest.setEmail(user.getEmail());
        loginRequest.setPassword("TestPassword123!");

        CustomUserDetails principal = new CustomUserDetails(user);

        authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
        );
    }

    @Test
    void shouldAuthenticateValidUser() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        Authentication result = authService.authenticate(loginRequest);

        assertNotNull(result);
        assertTrue(result.isAuthenticated());
        assertSame(authentication, result);

        verify(authenticationManager)
                .authenticate(any(Authentication.class));

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void shouldUpdateLastLoginAfterSuccessfulAuthentication() {
        assertNull(user.getLastLogin());

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        authService.authenticate(loginRequest);

        assertNotNull(user.getLastLogin());

        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectInvalidCredentials() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.authenticate(loginRequest)
        );

        verifyNoInteractions(userRepository);
        assertNull(user.getLastLogin());
    }

    @Test
    void shouldRejectDisabledAccount() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new DisabledException("Account is not active"));

        assertThrows(
                DisabledException.class,
                () -> authService.authenticate(loginRequest)
        );

        verifyNoInteractions(userRepository);
        assertNull(user.getLastLogin());
    }

    @Test
    void shouldReturnCurrentAuthenticatedUser() {
        UserResponse expectedResponse = new UserResponse();
        expectedResponse.setId(1L);
        expectedResponse.setEmail(user.getEmail());
        expectedResponse.setRole(Role.ADMIN);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userMapper.toResponse(user))
                .thenReturn(expectedResponse);

        UserResponse result = authService.getCurrentUser(authentication);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(Role.ADMIN, result.getRole());

        verify(userRepository).findById(1L);
        verify(userMapper).toResponse(user);
    }
}