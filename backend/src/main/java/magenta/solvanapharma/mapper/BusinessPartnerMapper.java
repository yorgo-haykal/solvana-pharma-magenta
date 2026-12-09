package magenta.solvanapharma.mapper;

import magenta.solvanapharma.dto.BusinessPartnerResponse;
import magenta.solvanapharma.model.BusinessPartner;
import org.springframework.stereotype.Component;

@Component
public class BusinessPartnerMapper {

    public BusinessPartnerResponse toResponse(BusinessPartner partner) {
        return new BusinessPartnerResponse(
                partner.getId(),
                partner.getName(),
                partner.getOfficialCode(),
                partner.getCountry(),
                partner.getType(),
                partner.isActive());
    }
}