package vn.edu.vnu.uet.nckh.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

@Component
public class SecurityIntrusionRecorder {
    private final IAuditLogSystem audit;

    SecurityIntrusionRecorder(IAuditLogSystem audit) {
        this.audit = audit;
    }

    public void record(HttpServletRequest request, String action, String reason) {
        if (!request.getRequestURI().startsWith("/api/")) return;
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var actor = authentication != null && authentication.getPrincipal() instanceof PrincipalAccount principal
                ? principal.id()
                : null;
        try {
            audit.recordRejectedLog(new AuditEvent(
                    actor,
                    request.getRemoteAddr(),
                    action,
                    "HttpRequest",
                    null,
                    Map.of(),
                    Map.of("path", request.getRequestURI(), "method", request.getMethod(), "reason", reason)));
        } catch (RuntimeException failure) {
            LoggerFactory.getLogger(getClass()).warn("Không thể ghi nhật ký từ chối quyền", failure);
        }
    }
}
