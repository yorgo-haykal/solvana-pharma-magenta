package magenta.solvanapharma.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.SiteType;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "site")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "site_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Site {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_site")
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 255)
    private String address;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(name = "post_code", nullable = false, length = 20)
    private String postCode;
    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_region", nullable = false)
    private Region region;

    public abstract SiteType getSiteType();
}