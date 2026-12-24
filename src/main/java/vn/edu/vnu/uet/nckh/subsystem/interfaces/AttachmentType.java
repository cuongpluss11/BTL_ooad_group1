package vn.edu.vnu.uet.nckh.subsystem.interfaces;

public enum AttachmentType {
    CV(5),
    PROGRESS_REPORT(50),
    GUIDANCE_DOC(50),
    APPEAL_EVIDENCE(50),
    ERROR_ATTACHMENT(10),
    CHAT_ATTACHMENT(10);

    private final int maxMb;

    AttachmentType(int maxMb) {
        this.maxMb = maxMb;
    }

    public long maxBytes() {
        return maxMb * 1024L * 1024;
    }
}
