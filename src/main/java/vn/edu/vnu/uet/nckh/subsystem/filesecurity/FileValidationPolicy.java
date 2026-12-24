package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AttachmentType;

@Component
class FileValidationPolicy {
    static final Set<String> BLOCKED_EXTENSIONS = Set.of("exe", "bat", "sh", "vbs", "cmd", "msi");
    private final AdminDB admin;

    FileValidationPolicy(AdminDB admin) {
        this.admin = admin;
    }

    String validateFileName(String rawName) {
        String name = text(rawName, 255, "Tên tệp");
        require(
                !name.contains("/") && !name.contains("\\") && name.chars().noneMatch(Character::isISOControl),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Tên tệp không được chứa ký tự điều khiển hoặc dấu gạch chéo (/, \\).");
        return name;
    }

    String extractExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        require(
                dot > 0 && dot < fileName.length() - 1,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Tệp cần có phần mở rộng (ví dụ: .pdf, .docx).");
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    long maxBytesFor(AttachmentType type) {
        int fallbackMb = (int) (type.maxBytes() / (1024L * 1024L));
        int configuredMb = admin.getIntConfigValue("max_upload_mb." + type.name(), fallbackMb);
        return Math.min(type.maxBytes(), configuredMb * 1024L * 1024L);
    }

    void validatePreScan(String extension, long sizeBytes, long limitBytes, AttachmentType type) {
        require(
                !BLOCKED_EXTENSIONS.contains(extension),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Không hỗ trợ tệp thực thi (.exe, .bat, .sh, .vbs, .cmd, .msi). Hãy chọn tài liệu hợp lệ.");
        require(
                sizeBytes > 0 && sizeBytes <= limitBytes,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Tệp rỗng hoặc vượt quá " + (limitBytes / (1024 * 1024)) + " MB. Hãy chọn tệp nhỏ hơn.");
        // Raw text EICAR reaches ClamAV before regular format validation.
        require(
                allowedExtensions(type).contains(extension) || "txt".equals(extension),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Định dạng tệp không được chấp nhận cho mục này. Kiểm tra đuôi tệp cho phép ngay tại ô tải lên.");
    }

    String validatePostScanAndDetectContentType(Path path, String extension, AttachmentType type) throws IOException {
        require(
                allowedExtensions(type).contains(extension),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Định dạng tệp không được chấp nhận cho mục này. Kiểm tra đuôi tệp cho phép ngay tại ô tải lên.");
        return detectContentType(path, extension);
    }

    static Set<String> allowedExtensions(AttachmentType type) {
        return switch (type) {
            case CV -> Set.of("pdf", "png", "jpg", "jpeg");
            case PROGRESS_REPORT -> Set.of("pdf", "docx", "rar", "zip");
            case GUIDANCE_DOC -> Set.of("pdf", "docx", "pptx", "rar", "zip");
            case APPEAL_EVIDENCE -> Set.of("pdf", "docx", "zip");
            case ERROR_ATTACHMENT -> Set.of("pdf", "png", "jpg", "jpeg", "zip");
            case CHAT_ATTACHMENT -> Set.of("png", "jpg", "jpeg", "pdf", "docx", "pptx", "zip");
        };
    }

    static String detectContentType(Path path, String extension) throws IOException {
        byte[] header;
        try (var input = Files.newInputStream(path)) {
            header = input.readNBytes(8);
        }
        String prefix = HexFormat.of().formatHex(header);
        String type =
                switch (extension) {
                    case "pdf" -> prefix.startsWith("255044462d") ? "application/pdf" : null;
                    case "png" -> prefix.startsWith("89504e470d0a1a0a") ? "image/png" : null;
                    case "jpg", "jpeg" -> prefix.startsWith("ffd8ff") ? "image/jpeg" : null;
                    case "docx", "pptx", "zip" -> {
                        if (!prefix.startsWith("504b0304")) yield null;
                        try (var zip = new ZipFile(path.toFile())) {
                            if ("zip".equals(extension)) yield zip.size() > 0 ? "application/zip" : null;
                            if (zip.getEntry("[Content_Types].xml") == null) yield null;
                            if ("docx".equals(extension) && zip.getEntry("word/document.xml") != null)
                                yield "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                            if ("pptx".equals(extension) && zip.getEntry("ppt/presentation.xml") != null)
                                yield "application/vnd.openxmlformats-officedocument.presentationml.presentation";
                            yield null;
                        } catch (ZipException ex) {
                            yield null;
                        }
                    }
                    case "rar" -> prefix.startsWith("526172211a0700") || prefix.startsWith("526172211a070100")
                            ? "application/vnd.rar"
                            : null;
                    default -> null;
                };
        require(
                type != null,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Nội dung tệp không khớp phần mở rộng (có thể tệp bị hỏng hoặc đã đổi đuôi).");
        return type;
    }
}
