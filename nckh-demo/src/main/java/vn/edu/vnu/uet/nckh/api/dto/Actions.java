package vn.edu.vnu.uet.nckh.api.dto;

import java.util.List;
import vn.edu.vnu.uet.nckh.domain.enums.RoleCode;

public final class Actions {
    private Actions() {}
    public record Reason(String reason) {}
    public record Login(String username,String password) {}
    public record Roles(List<RoleCode> roles) {}
    public record ScheduleNote(String note) {}
    public record Announcement(String title,String content,String channel) {}
    public record Identifier(String id) {}
}
