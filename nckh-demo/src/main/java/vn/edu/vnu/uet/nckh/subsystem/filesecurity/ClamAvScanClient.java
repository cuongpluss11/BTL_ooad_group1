package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

@Component
class ClamAvScanClient {
    static final String EICAR_SHA256 = "275a021bbfb6489e54d471899f7db9d1663fc695ec2fe2a2c4538aabf651fd0f";
    private static final int DEFAULT_TIMEOUT_MS = 30000;
    private static final int STREAM_BUFFER_BYTES = 262144;
    private final String host;
    private final int port;
    private final int timeoutMs;
    private final boolean mock;

    @Autowired
    ClamAvScanClient(
            @Value("${nckh.clamd-host}") String host,
            @Value("${nckh.clamd-port}") int port,
            @Value("${nckh.clamd-timeout-ms:30000}") int timeoutMs,
            Environment env) {
        this(host, port, timeoutMs, env.acceptsProfiles(Profiles.of("demo-mock-clamav")));
    }

    ClamAvScanClient(String host, int port, boolean mock) {
        this(host, port, DEFAULT_TIMEOUT_MS, mock);
    }

    ClamAvScanClient(String host, int port, int timeoutMs, boolean mock) {
        this.host = host;
        this.port = port;
        this.timeoutMs = timeoutMs;
        this.mock = mock;
    }

    boolean infected(Path file, String sha256) throws IOException {
        if (mock) return EICAR_SHA256.equalsIgnoreCase(sha256);
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2500);
            socket.setSoTimeout(timeoutMs);
            try (var input = Files.newInputStream(file)) {
                var output =
                        new DataOutputStream(new BufferedOutputStream(socket.getOutputStream(), STREAM_BUFFER_BYTES));
                output.write("zINSTREAM\0".getBytes(StandardCharsets.US_ASCII));
                byte[] buffer = new byte[STREAM_BUFFER_BYTES];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    output.writeInt(length);
                    output.write(buffer, 0, length);
                }
                output.writeInt(0);
                output.flush();
                var reply = new StringBuilder();
                var server = new BufferedInputStream(socket.getInputStream());
                int character;
                while ((character = server.read()) > 0 && character != '\n' && reply.length() < 400)
                    reply.append((char) character);
                return switch (reply.toString().strip()) {
                    case "stream: OK" -> false;
                    default -> {
                        if (reply.toString().endsWith(" FOUND")) yield true;
                        throw new IOException("ClamAV không cho kết luận sạch");
                    }
                };
            }
        }
    }
}
