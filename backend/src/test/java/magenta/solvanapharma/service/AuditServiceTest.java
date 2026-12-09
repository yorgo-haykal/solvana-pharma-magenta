package magenta.solvanapharma.service;

import magenta.solvanapharma.enums.AuditAction;
import magenta.solvanapharma.model.AuditLog;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditService auditService;

    private AuditLog recordAndCapture(User actor, String details) {
        AuditAction action = AuditAction.values()[0];
        auditService.record(action, actor, "User", 5L, details);
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void recordSavesEntryWithGivenValues() {
        User actor = new User();

        AuditLog saved = recordAndCapture(actor, "created");

        assertThat(saved.getAction()).isEqualTo(AuditAction.values()[0]);
        assertThat(saved.getActor()).isSameAs(actor);
        assertThat(saved.getEntityType()).isEqualTo("User");
        assertThat(saved.getEntityId()).isEqualTo(5L);
        assertThat(saved.getDetails()).isEqualTo("created");
    }

    @Test
    void recordAcceptsMissingActor() {
        AuditLog saved = recordAndCapture(null, "system job");

        assertThat(saved.getActor()).isNull();
    }

    @Test
    void recordRedactsSecretsBeforeSaving() {
        AuditLog saved = recordAndCapture(new User(), "login with password=abc123");

        assertThat(saved.getDetails()).isEqualTo("[redacted]");
    }

    @Test
    void sanitizeKeepsNullAsNull() {
        assertThat(auditService.sanitize(null)).isNull();
    }

    @Test
    void sanitizeKeepsNormalDetails() {
        assertThat(auditService.sanitize("user created")).isEqualTo("user created");
    }

    @Test
    void sanitizeRedactsSensitiveWordsInAnyCase() {
        assertThat(auditService.sanitize("password=abc")).isEqualTo("[redacted]");
        assertThat(auditService.sanitize("Authorization: Bearer xyz")).isEqualTo("[redacted]");
        assertThat(auditService.sanitize("my API_KEY is 42")).isEqualTo("[redacted]");
        assertThat(auditService.sanitize("reset TOKEN sent")).isEqualTo("[redacted]");
    }

    @Test
    void sanitizeTruncatesDetailsLongerThan500() {
        String result = auditService.sanitize("a".repeat(600));

        assertThat(result).hasSize(500);
    }

    @Test
    void sanitizeKeepsDetailsOfExactly500() {
        String details = "a".repeat(500);

        assertThat(auditService.sanitize(details)).isEqualTo(details);
    }
}