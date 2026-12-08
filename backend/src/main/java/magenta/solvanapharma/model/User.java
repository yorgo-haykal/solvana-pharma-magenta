package magenta.solvanapharma.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "user_account")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long id;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    @Column(nullable = false, length = 120, unique = true)
    private String email;
    @Column(nullable = false, length = 255)
    private String password;
    @Column(length = 20)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")
    private Role role;
    @Enumerated(EnumType.STRING)
    private UserStatus status;
    @CreationTimestamp
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_site")
    private Site site;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_business_partner")
    private BusinessPartner businessPartner;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_region")
    private Region region;
}
