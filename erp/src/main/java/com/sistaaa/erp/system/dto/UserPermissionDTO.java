package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserPermissionDTO {
    @NotNull(message = "permissionId 不能为空")
    private Long permissionId;

    /** 1 额外授予，2 显式拒绝 */
    @NotNull(message = "effect 不能为空")
    private Integer effect;

    private LocalDateTime expiresAt;
}
