package vn.edu.vnu.uet.nckh.domain.model;

import vn.edu.vnu.uet.nckh.domain.enums.RoleCodeEnum;

public record Role(String roleId, RoleCodeEnum roleCode, String roleName, String description) {
    public String getAuthorityName() {
        return "ROLE_" + roleCode.name();
    }
}
