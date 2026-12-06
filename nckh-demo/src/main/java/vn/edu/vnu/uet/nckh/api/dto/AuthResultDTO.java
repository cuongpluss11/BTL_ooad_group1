package vn.edu.vnu.uet.nckh.api.dto;

import java.util.List;

public record AuthResultDTO(String id, String username, String fullName, List<String> roles) {
    public record CsrfTokenDTO(String token) {}
}
