package magenta.solvanapharma.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.Role;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserRequest {
    @NotBlank
    @Size(max = 50)
    private String firstName;
    @NotBlank @Size(max = 50)
    private String lastName;
    @NotBlank @Email
    @Size(max = 120)
    private String email;
    @Size(max = 20)
    private String phone;
    @NotNull
    private Role role;
    private Long siteId;
    private Long regionId;
    private Long businessPartnerId;
}
