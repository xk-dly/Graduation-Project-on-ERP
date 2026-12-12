package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class PermissionVO {
    private Long id;
    private String recordId;
    private Long parentId;
    private String permissionCode;
    private String permissionName;
    private Integer permissionType;
    private String module;
    private String path;
    private String component;
    private String icon;
    private String apiMethod;
    private String apiPath;
    private Integer visible;
    private Integer sortOrder;
    private Integer status;
    private List<PermissionVO> children;
}
