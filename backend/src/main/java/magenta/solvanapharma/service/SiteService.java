package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.enums.SiteType;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.Site;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.SiteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SiteService {

    private final SiteRepository siteRepository;

    public List<Site> findVisibleTo(User caller, Long regionId, SiteType type, Boolean active) {
        List<Site> visible = switch (caller.getRole()) {
            case ADMIN, QUALITY -> siteRepository.findAll();
            case REGIONAL_PLANNER -> caller.getRegion() == null
                    ? List.of()
                    : siteRepository.findByRegionId(caller.getRegion().getId());
            case PHARMACIST -> caller.getSite() == null
                    ? List.of()
                    : List.of(caller.getSite());
            case EXTERNAL_PARTNER -> throw new AccessDeniedException("Not allowed to list sites");
        };
        return visible.stream()
                .filter(site -> regionId == null || site.getRegion().getId().equals(regionId))
                .filter(site -> type == null || site.getSiteType() == type)
                .filter(site -> active == null || site.isActive() == active)
                .toList();
    }

    public Site findVisibleById(User caller, Long id) {
        Site site = siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site", id));
        boolean visible = findVisibleTo(caller, null, null, null).stream()
                .anyMatch(candidate -> candidate.getId().equals(site.getId()));
        if (!visible) {
            throw new AccessDeniedException("Site " + id + " is outside your scope");
        }
        return site;
    }
}