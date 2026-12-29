package magenta.solvanapharma.mapper;

import lombok.AllArgsConstructor;
import magenta.solvanapharma.dto.user.UserRequest;
import magenta.solvanapharma.dto.user.UserResponse;
import magenta.solvanapharma.dto.user.UpdateUserRequest;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.BusinessPartnerRepository;
import magenta.solvanapharma.repository.RegionRepository;
import magenta.solvanapharma.repository.SiteRepository;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UserMapper {
    private final SiteRepository siteRepository;
    private final RegionRepository regionRepository;
    private final BusinessPartnerRepository businessPartnerRepository;

    public User toEntity(UserRequest userRequest) {
        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword());
        user.setPhone(userRequest.getPhone());
        user.setRole(userRequest.getRole());
        user.setStatus(userRequest.getStatus());
        if (userRequest.getIdSite() != null) {
            user.setSite(siteRepository.getReferenceById(userRequest.getIdSite()));
        }
        if (userRequest.getIdRegion() != null) {
            user.setRegion(regionRepository.getReferenceById(userRequest.getIdRegion()));
        }
        if (userRequest.getIdBusinessPartner() != null) {
            user.setBusinessPartner(businessPartnerRepository.getReferenceById(userRequest.getIdBusinessPartner()));
        }

        return user;
    }

    public  User toEntity(UpdateUserRequest updateUserRequest) {
        User user = new User();
        user.setFirstName(updateUserRequest.getFirstName());
        user.setLastName(updateUserRequest.getLastName());
        user.setEmail(updateUserRequest.getEmail());
        user.setPhone(updateUserRequest.getPhone());
        user.setRole(updateUserRequest.getRole());

        if (updateUserRequest.getSiteId() != null) {
            user.setSite(siteRepository.getReferenceById(updateUserRequest.getSiteId()));
        }
        if (updateUserRequest.getRegionId() != null) {
            user.setRegion(regionRepository.getReferenceById(updateUserRequest.getRegionId()));
        }
        if (updateUserRequest.getBusinessPartnerId() != null) {
            user.setBusinessPartner(businessPartnerRepository.getReferenceById(updateUserRequest.getBusinessPartnerId()));
        }

        return user;
    }

    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreationDate());
        response.setLastLoginAt(user.getLastLogin());
        response.setSiteId(
                user.getSite() != null
                        ? user.getSite().getId() : null
        );
        response.setRegionId(
                user.getRegion() != null
                        ? user.getRegion().getId() : null
        );
        response.setBusinessPartnerId(
                user.getBusinessPartner() != null
                        ? user.getBusinessPartner().getId() : null
        );

        return response;
    }
}
