package magenta.solvanapharma.dto.user;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private Long id;
    private String lastName;
    private String firstName;
    private String email;
    private String phone;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    private Long siteId;
    private Long regionId;
    private Long businessPartnerId;
}
