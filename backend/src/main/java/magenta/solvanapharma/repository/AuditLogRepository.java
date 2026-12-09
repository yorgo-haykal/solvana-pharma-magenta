package magenta.solvanapharma.repository;

import magenta.solvanapharma.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> { }