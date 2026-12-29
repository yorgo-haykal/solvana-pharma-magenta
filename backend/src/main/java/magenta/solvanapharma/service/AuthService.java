package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.dto.auth.LoginRequest;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;
import magenta.solvanapharma.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import magenta.solvanapharma.dto.user.UserResponse;
import magenta.solvanapharma.mapper.UserMapper;
import magenta.solvanapharma.exception.UserNotFoundException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public Authentication authenticate(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userRepository.findById(principal.getId())
                .orElseThrow();

        user.setLastLogin(LocalDateTime.now());

        userRepository.save(user);

        return authentication;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() ->
                        new UserNotFoundException(principal.getId())
                );

        return userMapper.toResponse(user);
    }
}