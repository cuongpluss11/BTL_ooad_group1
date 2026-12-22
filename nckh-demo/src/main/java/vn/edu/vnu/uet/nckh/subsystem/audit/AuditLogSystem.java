package vn.edu.vnu.uet.nckh.subsystem.audit;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.id;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.domain.enums.ActorTypeEnum;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditLogFilter;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

@Component
class AuditLogSystem implements IAuditLogSystem {
    private final AdminDB db;
    private final UserDB users;
    private final ObjectMapper mapper;
    private final ApplicationEventPublisher events;

    AuditLogSystem(AdminDB db, UserDB users, ObjectMapper mapper, ApplicationEventPublisher events) {
        this.db = db;
        this.users = users;
        this.mapper = mapper;
        this.events = events;
    }

    @Override
    public void record(String actor, String action, String target, String targetId, Map<String, ?> data) {
        recordImmutableLog(new AuditEvent(actor, null, action, target, targetId, Map.of(), data));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void rejected(String actor, String ip, String action, String target, String targetId, Map<String, ?> data) {
        recordRejectedLog(new AuditEvent(actor, ip, action, target, targetId, Map.of(), data));
    }

    @Override
    public void recordImmutableLog(AuditEvent event) {
        insert(event, "SUCCESS");
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordRejectedLog(AuditEvent event) {
        insert(event, "REJECTED");
        if ("ACCESS_DENIED".equals(event.action())) events.publishEvent(event);
    }

    private void insert(AuditEvent event, String outcome) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var principal = authentication != null
                        && authentication.getPrincipal() instanceof PrincipalAccount actor
                        && actor.id().equals(event.actorId())
                ? actor
                : null;
        var request = RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                ? attrs.getRequest()
                : null;
        String ip = event.clientIp() != null ? event.clientIp() : request == null ? null : request.getRemoteAddr();
        String username = principal != null
                ? principal.username()
                : event.actorId() == null ? null : users.username(event.actorId());
        var roles = principal != null
                ? principal.roles()
                : event.actorId() == null ? List.<String>of() : users.roles(event.actorId());
        String activeRole = roles.size() == 1 ? roles.getFirst() : null;
        ActorTypeEnum actorType = event.actorId() != null
                ? ActorTypeEnum.USER
                : event.clientIp() != null ? ActorTypeEnum.UNAUTHENTICATED : ActorTypeEnum.SYSTEM;
        db.insertAuditLog(
                id(),
                actorType,
                username,
                activeRole,
                new AuditEvent(
                        event.actorId(),
                        ip,
                        event.action(),
                        event.target(),
                        event.targetId(),
                        AuditEventSanitizer.sanitize(event.previousData()),
                        AuditEventSanitizer.sanitize(event.newData())),
                outcome);
    }

    @Override
    public List<Map<String, Object>> retrieveAuditLogs(AuditLogFilter filter) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null
                && auth.getPrincipal() instanceof PrincipalAccount actor
                && !actor.roles().contains("ADMIN")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Chỉ Quản trị viên được tra cứu nhật ký hệ thống.");
        }
        return db.findAuditLogs(filter).stream()
                .map(row -> {
                    row.put("new_data_value", readMasked(row.get("new_data_value")));
                    row.put("previous_data_value", readMasked(row.get("previous_data_value")));
                    return row;
                })
                .toList();
    }

    private Object readMasked(Object json) {
        if (json == null) return null;
        try {
            Object data = mapper.readValue(json.toString(), Object.class);
            return ScoreMaskingFilter.mask(data instanceof Map<?, ?> map ? AuditEventSanitizer.sanitize(map) : data);
        } catch (JsonProcessingException e) {
            return "[MASKED]";
        }
    }
}
