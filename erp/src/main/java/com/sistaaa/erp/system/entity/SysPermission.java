package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
}
