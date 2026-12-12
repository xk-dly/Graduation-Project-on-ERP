package com.sistaaa.erp.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private Long userId;
    private String username;
    private Long employeeId;
    private Long deptId;
    private Integer dataScope;
    private Set<Long> customDeptIds;
    private Set<String> permissions;
}
