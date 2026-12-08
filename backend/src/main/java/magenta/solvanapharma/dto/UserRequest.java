package magenta.solvanapharma.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;

@Getter
@Setter
@NoArgsConstructor
public class UserRequest {
    @NotBlank
    @Size(max = 50)
    private String lastName;
    @NotBlank
    @Size(max = 50)
    private String firstName;
    @NotBlank
    @Size(max = 120)
    @Email
    private String email;
    @NotBlank
    @Size(min = 8)
    private String password;
    @Size(max = 20)
    private String phone;
    @NotNull
    private Role role;
    private UserStatus status;
    private Integer idSite;
    private Integer idRegion;
    private Integer idBusinessPartner;
}
