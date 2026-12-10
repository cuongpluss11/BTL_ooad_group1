package vn.edu.vnu.uet.nckh.api.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.SystemConfigDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.SystemConfigManager;
import vn.edu.vnu.uet.nckh.service.SystemConfigManager.ConfigUpdateInput;

@RestController
@RequestMapping("/api/v1/admin/configs")
@PreAuthorize("hasRole('ADMIN')")
class SystemConfigApiController {
    private final SystemConfigManager configs;

    SystemConfigApiController(SystemConfigManager configs) {
        this.configs = configs;
    }

    @GetMapping
    List<SystemConfigDTO> list() {
        return configs.list().stream().map(SystemConfigDTO::from).toList();
    }

    @PutMapping("/{key}")
    SystemConfigDTO update(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String key,
            @RequestBody ConfigUpdateInput input) {
        return SystemConfigDTO.from(configs.update(actor.id(), key, input == null ? null : input.value()));
    }
}
