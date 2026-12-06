package vn.edu.vnu.uet.nckh.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

@Component
public class SessionTokenStore {
    public static final String COOKIE = "NCKH_SESSION";
    private final UserDB users;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    SessionTokenStore(UserDB users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    public String create(String account) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        users.run("INSERT INTO user_sessions(session_token_hash,account_id,active_roles_json,last_accessed_at) VALUES(?,?,?,?)",
            digest(raw), account, users.encode(users.roles(account)), LocalDateTime.now(clock));
        return raw;
    }

    public PrincipalAccount authenticate(String raw, boolean touch) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{43}")) return null;
        String hash = digest(raw);
        var now = LocalDateTime.now(clock);
        var account = users.optional("""
            SELECT a.account_id,a.username,a.full_name,s.active_roles_json FROM user_sessions s
            JOIN accounts a ON a.account_id=s.account_id
            WHERE s.session_token_hash=? AND s.status='ACTIVE' AND a.status='ACTIVE' AND s.last_accessed_at>?
            """, hash, now.minusMinutes(30));
        if (account == null || (touch && users.run("""
            UPDATE user_sessions SET last_accessed_at=GREATEST(last_accessed_at,?)
            WHERE session_token_hash=? AND status='ACTIVE' AND last_accessed_at>?
            """, now, hash, now.minusMinutes(30)) == 0)) return null;
        try {
            var roles = new com.fasterxml.jackson.databind.ObjectMapper()
                .readerForListOf(String.class).<java.util.List<String>>readValue(account.get("active_roles_json").toString());
            return new PrincipalAccount((String) account.get("account_id"), (String) account.get("username"),
                (String) account.get("full_name"), roles, hash);
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Phiên có định dạng sai", error);
        }
    }

    public void revoke(String hash) {
        users.run("UPDATE user_sessions SET status='REVOKED',revoked_at=? WHERE session_token_hash=? AND status='ACTIVE'",
            LocalDateTime.now(clock), hash);
    }

    public void revokeDbSessionsInTx(String account) {
        users.run("UPDATE user_sessions SET status='REVOKED',revoked_at=? WHERE account_id=? AND status='ACTIVE'",
            LocalDateTime.now(clock), account);
    }

    public static String digest(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
