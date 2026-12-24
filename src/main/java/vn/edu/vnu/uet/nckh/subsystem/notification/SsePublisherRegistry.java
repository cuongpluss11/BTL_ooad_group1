package vn.edu.vnu.uet.nckh.subsystem.notification;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;

@Component
class SsePublisherRegistry {
    private record Connection(String account, String hash, SseEmitter emitter) {}

    private final Set<Connection> connections = ConcurrentHashMap.newKeySet();
    private final InteractionDB db;
    private final Clock clock;

    SsePublisherRegistry(InteractionDB db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    SseEmitter connect(String account, String hash) {
        var emitter = new SseEmitter(0L);
        var connection = new Connection(account, hash, emitter);
        emitter.onCompletion(() -> connections.remove(connection));
        emitter.onTimeout(() -> remove(connection));
        emitter.onError(error -> connections.remove(connection));
        connections.add(connection);
        if (valid(connection)) send(connection, "ready", "ok");
        else remove(connection);
        return emitter;
    }

    void publish(String account, String event, String id) {
        connections.stream()
                .filter(connection -> connection.account.equals(account))
                .forEach(connection -> {
                    if (valid(connection)) send(connection, event, id);
                    else remove(connection);
                });
    }

    void close(String account, String hash) {
        connections.stream()
                .filter(c -> c.account.equals(account) || c.hash.equals(hash))
                .forEach(c -> {
                    send(c, "session-ended", "expired");
                    remove(c);
                });
    }

    @Scheduled(fixedDelay = 15000, initialDelay = 15000)
    void heartbeat() {
        connections.forEach(connection -> {
            if (valid(connection)) send(connection, "heartbeat", "ok");
            else remove(connection);
        });
    }

    private boolean valid(Connection c) {
        return db.isSessionActive(c.hash, LocalDateTime.now(clock).minusMinutes(30));
    }

    private void send(Connection c, String event, String data) {
        try {
            c.emitter.send(SseEmitter.event().name(event).data(data));
        } catch (IOException | IllegalStateException error) {
            remove(c);
        }
    }

    private void remove(Connection c) {
        connections.remove(c);
        c.emitter.complete();
    }
}
