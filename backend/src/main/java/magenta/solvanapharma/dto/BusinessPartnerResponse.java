package magenta.solvanapharma.dto;

import magenta.solvanapharma.enums.PartnerType;

public record BusinessPartnerResponse(
        Long id,
        String name,
        String officialCode,
        String country,
        PartnerType type,
        boolean active) {
}