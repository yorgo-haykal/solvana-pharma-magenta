package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.security.CustomUserDetails;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionRegistry sessionRegistry;

    public void expireSessions(Long userId) {
        sessionRegistry.getAllPrincipals().stream()
                .filter(p -> p instanceof CustomUserDetails details && details.getId().equals(userId))
                .flatMap(p -> sessionRegistry.getAllSessions(p, false).stream())
                .forEach(SessionInformation::expireNow);
    }
}
