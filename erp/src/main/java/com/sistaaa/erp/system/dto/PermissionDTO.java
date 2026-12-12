package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PermissionDTO {
    private Long parentId;

    @NotBlank(message = "权限编码不能为空")
    private String permissionCode;

    @NotBlank(message = "权限名称不能为空")
    private String permissionName;

    @NotNull(message = "权限类型不能为空")
    private Integer permissionType;

    private String module;
    private String path;
    private String component;
    private String icon;
    private String apiMethod;
    private String apiPath;
    private Integer visible = 1;
    private Integer sortOrder = 0;
    private Integer status = 1;
}
