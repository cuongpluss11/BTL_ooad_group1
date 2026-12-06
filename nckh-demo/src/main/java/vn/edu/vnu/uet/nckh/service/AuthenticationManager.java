package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.LoginAttemptTracker;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class AuthenticationManager {
    private final UserDB db;
    private final SessionTokenStore sessions;
    private final LoginAttemptTracker tracker;
    private final AuthenticationProvider provider;
    private final IAuditLogSystem audit;
    private final INotificationSystem notify;
    private final Clock clock;

    AuthenticationManager(UserDB db, SessionTokenStore sessions, LoginAttemptTracker tracker, AuthenticationProvider provider,
                          IAuditLogSystem audit, INotificationSystem notify, Clock clock) {
        this.db=db; this.sessions=sessions; this.tracker=tracker; this.provider=provider;
        this.audit=audit; this.notify=notify; this.clock=clock;
    }

    public record LoginOutcome(String token, String id, String username, String name, java.util.List<String> roles) {}

    @Transactional
    public LoginOutcome login(String username, String password, String ip) {
        if (username == null || username.isBlank() || username.length() > 64 || password == null ||
            password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) return null;
        var account = db.findByUsername(username.strip());
        var now = LocalDateTime.now(clock);
        boolean passwordMatches;
        try {
            passwordMatches = provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(username.strip(),password)).isAuthenticated();
        } catch (AuthenticationException refused) {
            passwordMatches = false;
        }
        if (account == null) {
            boolean locked = tracker.unknownAttempt(ip,now);
            audit.rejected(null,ip,"LOGIN_FAILED","Account",null,Map.of());
            if (locked) alert(ip);
            return null;
        }
        String id = str(account,"account_id");
        LocalDateTime lockedUntil = time(account,"locked_until");
        if (!"ACTIVE".equals(account.get("status")) || (lockedUntil != null && now.isBefore(lockedUntil))) {
            audit.rejected(id,ip,"LOGIN_BLOCKED","Account",id,Map.of());
            return null;
        }
        if (!passwordMatches) {
            var start = time(account,"failed_window_start");
            int count = start != null && now.isBefore(start.plusMinutes(5)) ? number(account,"failed_login_attempts")+1 : 1;
            db.run("UPDATE accounts SET failed_login_attempts=?,failed_window_start=?,locked_until=? WHERE account_id=?",
                count,count == 1 ? now : start,count >= 5 ? now.plusMinutes(30) : null,id);
            audit.rejected(id,ip,"LOGIN_FAILED","Account",id,Map.of("attempts",count));
            if (count == 5) alert(ip);
            return null;
        }
        db.run("UPDATE accounts SET failed_login_attempts=0,failed_window_start=NULL,locked_until=NULL WHERE account_id=?",id);
        String token = sessions.create(id);
        audit.record(id,"LOGIN_SUCCEEDED","Account",id,Map.of());
        return new LoginOutcome(token,id,str(account,"username"),str(account,"full_name"),db.roles(id));
    }

    public void logout(PrincipalAccount actor) {
        sessions.revoke(actor.sessionHash());
        notify.closeSession(actor.sessionHash());
    }

    private void alert(String ip) {
        notify.send(null,db.activeWithRole("ADMIN"),"Cảnh báo đăng nhập",
            "Phát hiện 5 lần đăng nhập sai trong 5 phút từ " + ip + ". Tạm khóa 30 phút.","BOTH");
    }
}
