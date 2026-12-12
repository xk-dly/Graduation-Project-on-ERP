package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long parentId;
    private String deptCode;
    private String deptName;
    private Integer deptType;
    private Long leaderId;
    private Integer sortOrder;
    private Integer status;
    private String remark;
}
