package magenta.solvanapharma.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import magenta.solvanapharma.dto.user.TemporaryPasswordResponse;
import magenta.solvanapharma.dto.user.UserRequest;
import magenta.solvanapharma.dto.user.UserResponse;
import magenta.solvanapharma.dto.user.UpdateUserRequest;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.mapper.UserMapper;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.security.CustomUserDetails;
import magenta.solvanapharma.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;
    private final UserMapper mapper;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestParam(required = false) Role role,
                                                          @RequestParam(required = false) UserStatus status,
                                                          @RequestParam(required = false) Long siteId,
                                                          @RequestParam(required = false) Long businessPartnerId,
                                                          @RequestParam(required = false) Long regionId) {
        List<User> users = service.findFiltered(role, status, siteId, businessPartnerId, regionId);
        List<UserResponse> responses = users.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        User user = service.findById(userId);
        return ResponseEntity.ok(mapper.toResponse(user));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        User createdUser = service.createUser(mapper.toEntity(userRequest));
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(mapper.toResponse(createdUser));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long userId,
                                                   @Valid @RequestBody UpdateUserRequest updateUserRequest,
                                                   @AuthenticationPrincipal CustomUserDetails principal) {
        User updatedUser = service.updateUser(userId, mapper.toEntity(updateUserRequest), principal.getId());
        return ResponseEntity.ok(mapper.toResponse(updatedUser));
    }

    @PostMapping("/{userId}/reactivate")
    public ResponseEntity<UserResponse> reactivateAccount(@PathVariable Long userId,
                                                          @AuthenticationPrincipal CustomUserDetails principal) {
        User user = service.reactivateAccount(userId, principal.getId());
        return ResponseEntity.ok(mapper.toResponse(user));
    }

    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<UserResponse> deactivateAccount(@PathVariable Long userId,
                                                          @AuthenticationPrincipal CustomUserDetails principal) {
        User user = service.deactivateAccount(userId, principal.getId());
        return ResponseEntity.ok(mapper.toResponse(user));
    }

    @PostMapping("/{userId}/reset-password")
    public ResponseEntity<TemporaryPasswordResponse> resetPassword(@PathVariable Long userId,
                                                                   @AuthenticationPrincipal CustomUserDetails principal) {
        String temporaryPassword = service.resetPassword(userId, principal.getId());
        return ResponseEntity.ok(new TemporaryPasswordResponse(temporaryPassword));
    }
}
