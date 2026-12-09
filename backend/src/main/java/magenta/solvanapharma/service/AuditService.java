package magenta.solvanapharma.service;

import lombok.RequiredArgsConstructor;
import magenta.solvanapharma.enums.AuditAction;
import magenta.solvanapharma.model.AuditLog;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuditService {

    private static final int MAX_DETAILS_LENGTH = 500;
    private static final String REDACTED = "[redacted]";
    private static final Pattern SENSITIVE_WORDS = Pattern.compile(
            "(password|passwd|pwd|token|secret|authorization|bearer|api[_-]?key)",
            Pattern.CASE_INSENSITIVE);

    private final AuditLogRepository auditLogRepository;

    public AuditLog record(AuditAction action, User actor, String entityType, Long entityId, String details) {
        AuditLog entry = new AuditLog(action, actor, entityType, entityId, sanitize(details));
        return auditLogRepository.save(entry);
    }

    String sanitize(String details) {
        if (details == null) {
            return null;
        }
        if (SENSITIVE_WORDS.matcher(details).find()) {
            return REDACTED;
        }
        if (details.length() > MAX_DETAILS_LENGTH) {
            return details.substring(0, MAX_DETAILS_LENGTH);
        }
        return details;
    }
}