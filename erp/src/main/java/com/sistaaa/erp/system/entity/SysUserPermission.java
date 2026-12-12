package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_permission")
public class SysUserPermission {
    private Long userId;
    private Long permissionId;
    private Integer effect;
    private Long sourceRoleId;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private Long createdBy;
}
