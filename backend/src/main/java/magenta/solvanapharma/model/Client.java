package magenta.solvanapharma.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import magenta.solvanapharma.enums.ClientType;
import magenta.solvanapharma.enums.SiteType;

@Entity
@Getter
@Setter
@NoArgsConstructor
@DiscriminatorValue("CLIENT")
public class Client extends Site {
    @Enumerated(EnumType.STRING)
    @Column(name = "client_type")
    private ClientType clientType;

    @Override
    public SiteType getSiteType() {
        return SiteType.CLIENT;
    }
}