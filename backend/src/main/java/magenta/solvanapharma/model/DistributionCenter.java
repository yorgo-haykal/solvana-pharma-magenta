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
@DiscriminatorValue("DISTRIBUTION_CENTER")
public class DistributionCenter extends Site {
    @Column(name = "capacity")
    private Integer capacity;
    @Column(name = "cold_storage")
    private Boolean coldStorage;

    @Override
    public SiteType getSiteType() {
        return SiteType.DISTRIBUTION_CENTER;
    }
}