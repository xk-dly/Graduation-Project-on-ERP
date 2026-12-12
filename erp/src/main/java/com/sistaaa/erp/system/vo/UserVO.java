package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String recordId;
    private String username;
    private String realName;
    private Long employeeId;
    private Long deptId;
    private String deptName;
    private String email;
    private String phone;
    private Integer status;
    private Integer dataScopeOverride;
    private Integer mustChangePassword;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private List<Long> roleIds;
    private List<String> roleNames;
}
