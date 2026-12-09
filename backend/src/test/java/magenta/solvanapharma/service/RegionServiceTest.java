package magenta.solvanapharma.service;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.DistributionCenter;
import magenta.solvanapharma.model.Region;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.RegionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegionServiceTest {

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private RegionService regionService;

    private User userWithRole(Role role) {
        User user = new User();
        user.setRole(role);
        return user;
    }

    private Region region(Long id) {
        Region region = new Region();
        region.setId(id);
        return region;
    }

    @Test
    void adminSeesAllRegions() {
        when(regionRepository.findAll()).thenReturn(List.of(region(1L), region(2L)));

        List<Region> result = regionService.findVisibleTo(userWithRole(Role.ADMIN), null);

        assertThat(result).hasSize(2);
    }

    @Test
    void externalPartnerIsDenied() {
        User partner = userWithRole(Role.EXTERNAL_PARTNER);

        assertThatThrownBy(() -> regionService.findVisibleTo(partner, null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void regionalPlannerSeesOnlyOwnRegion() {
        Region mine = region(1L);
        User planner = userWithRole(Role.REGIONAL_PLANNER);
        planner.setRegion(mine);

        List<Region> result = regionService.findVisibleTo(planner, null);

        assertThat(result).containsExactly(mine);
    }

    @Test
    void pharmacistSeesRegionOfOwnSite() {
        Region region = region(1L);
        DistributionCenter site = new DistributionCenter();
        site.setRegion(region);
        User pharmacist = userWithRole(Role.PHARMACIST);
        pharmacist.setSite(site);

        List<Region> result = regionService.findVisibleTo(pharmacist, null);

        assertThat(result).containsExactly(region);
    }

    @Test
    void pharmacistWithoutSiteSeesNothing() {
        User pharmacist = userWithRole(Role.PHARMACIST);

        List<Region> result = regionService.findVisibleTo(pharmacist, null);

        assertThat(result).isEmpty();
    }

    @Test
    void filtersByActive() {
        Region active = region(1L);
        Region inactive = region(2L);
        inactive.setActive(false);
        when(regionRepository.findAll()).thenReturn(List.of(active, inactive));

        List<Region> result = regionService.findVisibleTo(userWithRole(Role.ADMIN), true);

        assertThat(result).containsExactly(active);
    }

    @Test
    void findByIdUnknownThrowsNotFound() {
        when(regionRepository.findById(99L)).thenReturn(Optional.empty());
        User admin = userWithRole(Role.ADMIN);

        assertThatThrownBy(() -> regionService.findVisibleById(admin, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void regionalPlannerCannotReadAnotherRegion() {
        Region mine = region(1L);
        Region other = region(2L);
        User planner = userWithRole(Role.REGIONAL_PLANNER);
        planner.setRegion(mine);
        when(regionRepository.findById(2L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> regionService.findVisibleById(planner, 2L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void regionalPlannerCanReadOwnRegion() {
        Region mine = region(1L);
        User planner = userWithRole(Role.REGIONAL_PLANNER);
        planner.setRegion(mine);
        when(regionRepository.findById(1L)).thenReturn(Optional.of(mine));

        Region result = regionService.findVisibleById(planner, 1L);

        assertThat(result).isSameAs(mine);
    }
}