package magenta.solvanapharma.service;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.exception.ResourceNotFoundException;
import magenta.solvanapharma.model.BusinessPartner;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.BusinessPartnerRepository;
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
class BusinessPartnerServiceTest {

    @Mock
    private BusinessPartnerRepository businessPartnerRepository;

    @InjectMocks
    private BusinessPartnerService businessPartnerService;

    private User userWithRole(Role role) {
        User user = new User();
        user.setRole(role);
        return user;
    }

    private BusinessPartner partner(Long id, String name) {
        BusinessPartner partner = new BusinessPartner();
        partner.setId(id);
        partner.setName(name);
        return partner;
    }

    @Test
    void adminSeesAllPartners() {
        List<BusinessPartner> partners = List.of(partner(1L, "A"), partner(2L, "B"));
        when(businessPartnerRepository.findAll()).thenReturn(partners);

        List<BusinessPartner> result = businessPartnerService.findVisibleTo(userWithRole(Role.ADMIN), null, null);

        assertThat(result).hasSize(2);
    }

    @Test
    void pharmacistIsDenied() {
        User pharmacist = userWithRole(Role.PHARMACIST);

        assertThatThrownBy(() -> businessPartnerService.findVisibleTo(pharmacist, null, null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void externalPartnerSeesOnlyOwnOrganization() {
        BusinessPartner mine = partner(1L, "Mine");
        User user = userWithRole(Role.EXTERNAL_PARTNER);
        user.setBusinessPartner(mine);

        List<BusinessPartner> result = businessPartnerService.findVisibleTo(user, null, null);

        assertThat(result).containsExactly(mine);
    }

    @Test
    void externalPartnerWithoutOrganizationSeesNothing() {
        User user = userWithRole(Role.EXTERNAL_PARTNER);

        List<BusinessPartner> result = businessPartnerService.findVisibleTo(user, null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void filtersByActive() {
        BusinessPartner active = partner(1L, "Active");
        BusinessPartner inactive = partner(2L, "Inactive");
        inactive.setActive(false);
        when(businessPartnerRepository.findAll()).thenReturn(List.of(active, inactive));

        List<BusinessPartner> result = businessPartnerService.findVisibleTo(userWithRole(Role.ADMIN), null, true);

        assertThat(result).containsExactly(active);
    }

    @Test
    void findByIdUnknownThrowsNotFound() {
        when(businessPartnerRepository.findById(99L)).thenReturn(Optional.empty());
        User admin = userWithRole(Role.ADMIN);

        assertThatThrownBy(() -> businessPartnerService.findVisibleById(admin, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void externalPartnerCannotReadAnotherOrganization() {
        BusinessPartner mine = partner(1L, "Mine");
        BusinessPartner other = partner(2L, "Other");
        User user = userWithRole(Role.EXTERNAL_PARTNER);
        user.setBusinessPartner(mine);
        when(businessPartnerRepository.findById(2L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> businessPartnerService.findVisibleById(user, 2L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void externalPartnerCanReadOwnOrganization() {
        BusinessPartner mine = partner(1L, "Mine");
        User user = userWithRole(Role.EXTERNAL_PARTNER);
        user.setBusinessPartner(mine);
        when(businessPartnerRepository.findById(1L)).thenReturn(Optional.of(mine));

        BusinessPartner result = businessPartnerService.findVisibleById(user, 1L);

        assertThat(result).isSameAs(mine);
    }
}