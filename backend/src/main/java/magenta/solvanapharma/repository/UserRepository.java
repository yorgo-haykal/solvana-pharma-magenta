package magenta.solvanapharma.repository;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE (:role IS NULL OR u.role = :role) " +
            "AND (:status IS NULL OR u.status = :status) " +
            "AND (:siteId IS NULL OR u.site.id = :siteId) " +
            "AND (:regionId IS NULL OR u.region.id = :regionId) " +
            "AND (:businessPartnerId IS NULL OR u.businessPartner.id = :businessPartnerId)")
    List<User> findFiltered(@Param("role") Role role,
                            @Param("status") UserStatus status,
                            @Param("siteId") Long siteId,
                            @Param("businessPartnerId") Long businessPartnerId,
                            @Param("regionId") Long regionId);

    int countByRoleAndStatus(Role role, UserStatus userStatus);
}
