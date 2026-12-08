package magenta.solvanapharma.mapper;

import magenta.solvanapharma.dto.SiteResponse;
import magenta.solvanapharma.enums.ClientType;
import magenta.solvanapharma.model.Client;
import magenta.solvanapharma.model.DistributionCenter;
import magenta.solvanapharma.model.Site;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

@Component
public class SiteMapper {

    public SiteResponse toResponse(Site site) {
        Site actual = (Site) Hibernate.unproxy(site);
        ClientType clientType = null;
        Integer capacity = null;
        Boolean coldStorage = null;
        if (actual instanceof DistributionCenter center) {
            capacity = center.getCapacity();
            coldStorage = center.getColdStorage();
        } else if (actual instanceof Client client) {
            clientType = client.getClientType();
        }
        return new SiteResponse(
                actual.getId(),
                actual.getSiteType(),
                actual.getName(),
                actual.getAddress(),
                actual.getCity(),
                actual.getPostCode(),
                actual.isActive(),
                actual.getRegion().getId(),
                clientType,
                capacity,
                coldStorage);
    }
}