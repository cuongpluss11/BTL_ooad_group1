package vn.edu.vnu.uet.nckh.security;

import java.util.List;

public record PrincipalAccount(String id, String username, String fullName, List<String> roles, String sessionHash) {
    public boolean has(String role) {
        return roles.contains(role);
    }
}
