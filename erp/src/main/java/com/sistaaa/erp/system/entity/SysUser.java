package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;
    private String passwordHash;
    private String realName;
    private Long employeeId;
    private Long deptId;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private String applyReason;
    private Long auditUserId;
    private LocalDateTime auditAt;
    private String auditRemark;
    private Integer mustChangePassword;
    private Integer dataScopeOverride;
    private Integer loginFailCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime passwordUpdatedAt;
    private LocalDateTime lastLoginAt;
    private String remark;
}
