package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class RoleVO {
    private Long id;
    private String recordId;
    private String roleCode;
    private String roleName;
    private String description;
    private Integer roleLevel;
    private Integer dataScope;
    private Integer status;
    private Integer isBuiltin;
    private Integer sortOrder;
    private List<Long> permissionIds;
}
