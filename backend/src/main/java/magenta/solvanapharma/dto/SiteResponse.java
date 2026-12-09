package magenta.solvanapharma.dto;

import magenta.solvanapharma.enums.ClientType;
import magenta.solvanapharma.enums.SiteType;

public record SiteResponse(
        Long id,
        SiteType type,
        String name,
        String address,
        String city,
        String postCode,
        boolean active,
        Long regionId,
        ClientType clientType,
        Integer capacity,
        Boolean coldStorage) {
}