package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.enums.PartnerType;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.BusinessPartner;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.BusinessPartnerRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BusinessPartnerService {

    private final BusinessPartnerRepository businessPartnerRepository;

    public List<BusinessPartner> findVisibleTo(User caller, PartnerType type, Boolean active) {
        List<BusinessPartner> visible = switch (caller.getRole()) {
            case ADMIN, QUALITY, REGIONAL_PLANNER -> businessPartnerRepository.findAll();
            case EXTERNAL_PARTNER -> caller.getBusinessPartner() == null
                    ? List.of()
                    : List.of(caller.getBusinessPartner());
            case PHARMACIST -> throw new AccessDeniedException("Not allowed to list business partners");
        };
        return visible.stream()
                .filter(partner -> type == null || partner.getType() == type)
                .filter(partner -> active == null || partner.isActive() == active)
                .toList();
    }

    public BusinessPartner findVisibleById(User caller, Long id) {
        BusinessPartner partner = businessPartnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business partner", id));
        boolean visible = findVisibleTo(caller, null, null).stream()
                .anyMatch(candidate -> candidate.getId().equals(partner.getId()));
        if (!visible) {
            throw new AccessDeniedException("Business partner " + id + " is outside your scope");
        }
        return partner;
    }
}