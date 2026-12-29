package magenta.solvanapharma.service;

import lombok.AllArgsConstructor;
import magenta.solvanapharma.enums.AuditAction;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.exception.*;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;
import magenta.solvanapharma.security.PasswordGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Locale;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final SessionService sessionService;
    private final PasswordGenerator passwordGenerator;

    public User findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public List<User> findFiltered(Role role, UserStatus status, Long siteId, Long businessPartnerId, Long regionId) {
        return repository.findFiltered(role, status, siteId, businessPartnerId, regionId);
    }

    @Transactional
    public User createUser(User user) {
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));
        if (repository.findByEmail(user.getEmail()).isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            return repository.save(user);
        }
        throw new EmailAlreadyExistsException(user.getEmail());
    }

    @Transactional
    public User updateUser(Long id, User user, Long actorId) {
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));
        User existingUser = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        repository.findByEmail(user.getEmail())
                .filter(found -> !found.getId().equals(id))
                .ifPresent(found -> { throw new EmailAlreadyExistsException(user.getEmail()); });

        Role previousRole = existingUser.getRole();
        boolean roleChanged = previousRole != user.getRole();

        if (roleChanged) {
            checkNotLastAdmin(existingUser);
        }

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setRole(user.getRole());
        existingUser.setSite(user.getSite());
        existingUser.setBusinessPartner(user.getBusinessPartner());
        existingUser.setRegion(user.getRegion());

        auditService.record(
                roleChanged ? AuditAction.ROLE_CHANGED : AuditAction.USER_MODIFIED,
                repository.getReferenceById(actorId),
                "User", id,
                roleChanged ? "Role changed from " + previousRole + " to " + user.getRole() : "User details updated"
        );

        if (roleChanged) {
            sessionService.expireSessions(id);
        }

        return repository.save(existingUser);
    }

    @Transactional
    public User reactivateAccount(Long id, Long actorId) {
        User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));

        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new AccountAlreadyActivatedException(id);
        }

        UserStatus previous = user.getStatus(); // Used for the audit log

        user.setStatus(UserStatus.ACTIVE);

        auditService.record(
                AuditAction.USER_REACTIVATED,
                repository.getReferenceById(actorId),
                "User", id,
                "Status changed from " + previous + " to ACTIVE"
        );

        return repository.save(user);
    }

    @Transactional
    public User deactivateAccount(Long id, Long actorId) {
        User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new AccountAlreadyDeactivatedException(id);
        }

        // Check if the user is the last admin, don't deactivate the account if they are
        checkNotLastAdmin(user);

        UserStatus previous = user.getStatus(); // Used for the audit log

        user.setStatus(UserStatus.INACTIVE);

        auditService.record(
                AuditAction.USER_DEACTIVATED,
                repository.getReferenceById(actorId),
                "User", id,
                "Status changed from " + previous + " to INACTIVE"
        );

        // Close the deactivated user's session
        sessionService.expireSessions(id);

        return repository.save(user);
    }

    @Transactional
    public String resetPassword(Long id, Long actorId) {
        User user = findById(id);

        String temporaryPassword = passwordGenerator.generate();
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        repository.save(user);

        auditService.record(
                AuditAction.PASSWORD_RESET,
                repository.getReferenceById(actorId),
                "User", id,
                "Reset by administrator"
        );

        sessionService.expireSessions(id);

        return temporaryPassword;
    }

    private void checkNotLastAdmin(User user) {
        if (user.getRole() == Role.ADMIN
                && user.getStatus() == UserStatus.ACTIVE
                && repository.countByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE) <= 1) {
            throw new LastAdminException(user.getId());
        }
    }
}
