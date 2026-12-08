package magenta.solvanapharma.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.PartnerType;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "business_partner")
public class BusinessPartner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_business_partner")
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "official_code", nullable = false, unique = true, length = 50)
    private String officialCode;

    @Column(nullable = false, length = 100)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", nullable = false, length = 20)
    private PartnerType type;

    @Column(nullable = false)
    private boolean active = true;
}