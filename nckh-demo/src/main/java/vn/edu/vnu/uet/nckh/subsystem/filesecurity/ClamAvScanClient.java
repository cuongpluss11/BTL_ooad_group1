package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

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
    private final String host;
    private final int port;
    private final boolean mock;

    @Autowired
    ClamAvScanClient(@Value("${nckh.clamd-host}") String host, @Value("${nckh.clamd-port}") int port, Environment env) {
        this(host, port, env.acceptsProfiles(Profiles.of("demo-mock-clamav")));
    }

    ClamAvScanClient(String host, int port, boolean mock) {
        this.host = host;
        this.port = port;
        this.mock = mock;
    }

    boolean infected(Path file, String sha256) throws IOException {
        if (mock) return EICAR_SHA256.equalsIgnoreCase(sha256);
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2500);
            socket.setSoTimeout(8000);
            try (var input = Files.newInputStream(file)) {
                var output = new DataOutputStream(socket.getOutputStream());
                output.write("zINSTREAM\0".getBytes(StandardCharsets.US_ASCII));
                byte[] buffer = new byte[32768];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    output.writeInt(length);
                    output.write(buffer, 0, length);
                }
                output.writeInt(0);
                output.flush();
                var reply = new StringBuilder();
                var server = socket.getInputStream();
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
