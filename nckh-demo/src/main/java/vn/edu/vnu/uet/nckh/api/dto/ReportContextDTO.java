package vn.edu.vnu.uet.nckh.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;

public record ReportContextDTO(
        LocalDateTime reportDeadline, boolean submissionsOpen, int phaseNumber, List<ReportTypeEnum> reportTypes) {}
