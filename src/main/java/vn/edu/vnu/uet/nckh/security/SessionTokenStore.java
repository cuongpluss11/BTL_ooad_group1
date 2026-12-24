package vn.edu.vnu.uet.nckh.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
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
        users.saveSession(digest(raw), account, users.roles(account), LocalDateTime.now(clock));
        return raw;
    }

    public PrincipalAccount authenticate(String raw, boolean touch) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{43}")) return null;
        String hash = digest(raw);
        var now = LocalDateTime.now(clock);
        var cutoff = now.minusMinutes(30);
        var account = users.findActiveSession(hash, cutoff);
        if (account == null || (touch && !users.touchSession(hash, now, cutoff))) return null;
        try {
            var roles = new ObjectMapper()
                    .readerForListOf(String.class)
                    .<List<String>>readValue(account.get("active_roles_json").toString());
            return new PrincipalAccount(
                    (String) account.get("account_id"),
                    (String) account.get("username"),
                    (String) account.get("full_name"),
                    roles,
                    hash);
        } catch (IOException error) {
            throw new IllegalStateException("Phiên có định dạng sai", error);
        }
    }

    public void revoke(String hash) {
        users.revokeSession(hash, LocalDateTime.now(clock));
    }

    public void revokeDbSessionsInTx(String account) {
        users.revokeDbSessionsInTx(account, LocalDateTime.now(clock));
    }

    public static String digest(String raw) {
        try {
            return HexFormat.of()
                    .formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
