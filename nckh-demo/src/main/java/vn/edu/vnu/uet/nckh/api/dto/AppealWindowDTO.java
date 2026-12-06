package vn.edu.vnu.uet.nckh.api.dto;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.service.GradeAppealManager.AppealWindow;

public record AppealWindowDTO(boolean eligible, LocalDateTime publishedAt, LocalDateTime closesAt) {
    public static AppealWindowDTO from(AppealWindow window) {
        return new AppealWindowDTO(window.eligible(), window.publishedAt(), window.closesAt());
    }
}
