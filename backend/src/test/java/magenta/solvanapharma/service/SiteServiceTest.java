package magenta.solvanapharma.service;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.SiteType;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.Client;
import magenta.solvanapharma.model.DistributionCenter;
import magenta.solvanapharma.model.Region;
import magenta.solvanapharma.model.Site;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.SiteRepository;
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
class SiteServiceTest {

    @Mock
    private SiteRepository siteRepository;

    @InjectMocks
    private SiteService siteService;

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

    private DistributionCenter distributionCenter(Long id, Region region) {
        DistributionCenter center = new DistributionCenter();
        center.setId(id);
        center.setRegion(region);
        return center;
    }

    private Client client(Long id, Region region) {
        Client client = new Client();
        client.setId(id);
        client.setRegion(region);
        return client;
    }

    @Test
    void adminSeesAllSites() {
        Region region = region(1L);
        when(siteRepository.findAll()).thenReturn(
                List.of(distributionCenter(1L, region), client(2L, region)));

        List<Site> result = siteService.findVisibleTo(userWithRole(Role.ADMIN), null, null, null);

        assertThat(result).hasSize(2);
    }

    @Test
    void externalPartnerIsDenied() {
        User partner = userWithRole(Role.EXTERNAL_PARTNER);

        assertThatThrownBy(() -> siteService.findVisibleTo(partner, null, null, null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void regionalPlannerSeesSitesOfOwnRegion() {
        Region mine = region(1L);
        Site site = distributionCenter(1L, mine);
        User planner = userWithRole(Role.REGIONAL_PLANNER);
        planner.setRegion(mine);
        when(siteRepository.findByRegionId(1L)).thenReturn(List.of(site));

        List<Site> result = siteService.findVisibleTo(planner, null, null, null);

        assertThat(result).containsExactly(site);
    }

    @Test
    void regionalPlannerWithoutRegionSeesNothing() {
        User planner = userWithRole(Role.REGIONAL_PLANNER);

        List<Site> result = siteService.findVisibleTo(planner, null, null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void pharmacistSeesOnlyOwnSite() {
        Site mine = distributionCenter(1L, region(1L));
        User pharmacist = userWithRole(Role.PHARMACIST);
        pharmacist.setSite(mine);

        List<Site> result = siteService.findVisibleTo(pharmacist, null, null, null);

        assertThat(result).containsExactly(mine);
    }

    @Test
    void filtersByRegionId() {
        Site inRegionOne = distributionCenter(1L, region(1L));
        Site inRegionTwo = distributionCenter(2L, region(2L));
        when(siteRepository.findAll()).thenReturn(List.of(inRegionOne, inRegionTwo));

        List<Site> result = siteService.findVisibleTo(userWithRole(Role.ADMIN), 1L, null, null);

        assertThat(result).containsExactly(inRegionOne);
    }

    @Test
    void filtersByType() {
        Region region = region(1L);
        Site center = distributionCenter(1L, region);
        Site client = client(2L, region);
        when(siteRepository.findAll()).thenReturn(List.of(center, client));

        List<Site> result = siteService.findVisibleTo(userWithRole(Role.ADMIN), null, SiteType.CLIENT, null);

        assertThat(result).containsExactly(client);
    }

    @Test
    void findByIdUnknownThrowsNotFound() {
        when(siteRepository.findById(99L)).thenReturn(Optional.empty());
        User admin = userWithRole(Role.ADMIN);

        assertThatThrownBy(() -> siteService.findVisibleById(admin, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void pharmacistCannotReadAnotherSite() {
        Region region = region(1L);
        Site mine = distributionCenter(1L, region);
        Site other = distributionCenter(2L, region);
        User pharmacist = userWithRole(Role.PHARMACIST);
        pharmacist.setSite(mine);
        when(siteRepository.findById(2L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> siteService.findVisibleById(pharmacist, 2L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void pharmacistCanReadOwnSite() {
        Site mine = distributionCenter(1L, region(1L));
        User pharmacist = userWithRole(Role.PHARMACIST);
        pharmacist.setSite(mine);
        when(siteRepository.findById(1L)).thenReturn(Optional.of(mine));

        Site result = siteService.findVisibleById(pharmacist, 1L);

        assertThat(result).isSameAs(mine);
    }
}