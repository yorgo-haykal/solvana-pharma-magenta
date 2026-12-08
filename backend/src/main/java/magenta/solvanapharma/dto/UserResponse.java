package magenta.solvanapharma.dto;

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
    private LocalDateTime creationDate;
    private LocalDateTime lastLogin;
    private Integer idSite;
    private Integer idRegion;
    private Integer idBusinessPartner;
}
