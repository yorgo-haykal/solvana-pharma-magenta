package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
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

    private List<Region> singleOrEmpty(Region region) {
        return region == null ? List.of() : List.of(region);
    }
}