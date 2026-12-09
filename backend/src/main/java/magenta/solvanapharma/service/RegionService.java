package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.Region;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.RegionRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionService {

    private final RegionRepository regionRepository;

    public List<Region> findVisibleTo(User caller, Boolean active) {
        List<Region> visible = switch (caller.getRole()) {
            case ADMIN, QUALITY -> regionRepository.findAll();
            case REGIONAL_PLANNER -> singleOrEmpty(caller.getRegion());
            case PHARMACIST -> singleOrEmpty(
                    caller.getSite() == null ? null : caller.getSite().getRegion());
            case EXTERNAL_PARTNER -> throw new AccessDeniedException("Not allowed to list regions");
        };
        if (active == null) {
            return visible;
        }
        return visible.stream()
                .filter(region -> region.isActive() == active)
                .toList();
    }

    public Region findVisibleById(User caller, Long id) {
        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region", id));
        boolean visible = findVisibleTo(caller, null).stream()
                .anyMatch(candidate -> candidate.getId().equals(region.getId()));
        if (!visible) {
            throw new AccessDeniedException("Region " + id + " is outside your scope");
        }
        return region;
    }

    private List<Region> singleOrEmpty(Region region) {
        return region == null ? List.of() : List.of(region);
    }
}