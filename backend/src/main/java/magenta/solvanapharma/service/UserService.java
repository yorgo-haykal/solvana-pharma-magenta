package magenta.solvanapharma.service;

import lombok.AllArgsConstructor;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.exception.EmailAlreadyExistsException;
import magenta.solvanapharma.exception.UserNotFoundException;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repository;

    public User findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public List<User> findFiltered(Role role, UserStatus status, Integer siteId, Integer businessPartnerId, Integer regionId) {
        return repository.findFiltered(role, status, siteId, businessPartnerId, regionId);
    }

    @Transactional
    public User createUser(User user) {
        if (repository.findByEmail(user.getEmail()).isEmpty()){
            return repository.save(user);
        }
        throw new EmailAlreadyExistsException(user.getEmail());
    }

    @Transactional
    public User updateUser(Long id, User user) {
        User existingUser = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        repository.findByEmail(user.getEmail())
                .filter(found -> !found.getId().equals(id))
                .ifPresent(found -> { throw new EmailAlreadyExistsException(user.getEmail()); });

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPassword(user.getPassword());
        existingUser.setPhone(user.getPhone());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());
        existingUser.setIdSite(user.getIdSite());
        existingUser.setIdBusinessPartner(user.getIdBusinessPartner());
        existingUser.setIdRegion(user.getIdRegion());

        return repository.save(existingUser);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        repository.deleteById(id);
    }

}
