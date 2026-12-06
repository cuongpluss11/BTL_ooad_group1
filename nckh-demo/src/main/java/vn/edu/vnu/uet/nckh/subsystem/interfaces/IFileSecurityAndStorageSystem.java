package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.io.InputStream;
import org.springframework.core.io.Resource;
public interface IFileSecurityAndStorageSystem {
    enum Purpose {
        CV(5), PROGRESS_REPORT(50), GUIDANCE_DOC(50), APPEAL_EVIDENCE(50);
        private final int maxMb;
        Purpose(int maxMb) { this.maxMb = maxMb; }
        public long maxBytes() { return maxMb * 1024L * 1024; }
    }
    record Upload(String name, long size, InputStream input) {}
    record Download(String name, Resource resource) {}
    String store(String owner, String entityType, String entity, Purpose purpose, Upload upload);
    Download load(String entityType, String entity, String fileId);
    void remove(String entityType, String entity, String fileId);
}
