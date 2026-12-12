package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String roleCode;
    private String roleName;
    private String description;
    private Integer roleLevel;
    private Integer dataScope;
    private Integer status;
    private Integer isBuiltin;
    private Integer sortOrder;
}
