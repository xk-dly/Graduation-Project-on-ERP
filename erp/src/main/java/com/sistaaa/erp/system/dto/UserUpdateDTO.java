package com.sistaaa.erp.system.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private String realName;
    private String email;
    private String phone;
    private Long employeeId;
    private Long deptId;
    private Integer dataScopeOverride;
    private String remark;
}
