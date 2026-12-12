package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RoleDTO {
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    private String description;

    @NotNull(message = "角色层级不能为空")
    private Integer roleLevel;

    @NotNull(message = "数据范围不能为空")
    private Integer dataScope;

    private Integer status = 1;
    private Integer sortOrder = 0;
    private List<Long> permissionIds;
}
