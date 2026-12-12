package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class MenuVO {
    private Long id;
    private String recordId;
    private Long parentId;
    private String permissionCode;
    private String permissionName;
    private Integer permissionType;
    private String path;
    private String component;
    private String icon;
    private Integer visible;
    private Integer sortOrder;
    private List<MenuVO> children;
}
