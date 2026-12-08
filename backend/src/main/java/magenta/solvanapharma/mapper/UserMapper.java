package magenta.solvanapharma.mapper;

import magenta.solvanapharma.dto.UserRequest;
import magenta.solvanapharma.dto.UserResponse;
import magenta.solvanapharma.model.User;

public class UserMapper {
    public static User toEntity(UserRequest userRequest) {
        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword());
        user.setPhone(userRequest.getPhone());
        user.setRole(userRequest.getRole());
        user.setStatus(userRequest.getStatus());
        user.setIdSite(userRequest.getIdSite());
        user.setIdBusinessPartner(userRequest.getIdBusinessPartner());
        user.setIdRegion(userRequest.getIdRegion());

        return user;
    }

    public static UserResponse toResponse(User user) {
        UserResponse userResponse = new UserResponse();

        userResponse.setId(user.getId());
        userResponse.setEmail(user.getEmail());
        userResponse.setLastName(user.getLastName());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setRole(user.getRole());
        userResponse.setStatus(user.getStatus());
        userResponse.setPhone(user.getPhone());
        userResponse.setCreationDate(user.getCreationDate());
        userResponse.setLastLogin(user.getLastLogin());
        userResponse.setIdBusinessPartner(user.getIdBusinessPartner());
        userResponse.setIdRegion(user.getIdRegion());
        userResponse.setIdSite(user.getIdSite());

        return userResponse;
    }
}
