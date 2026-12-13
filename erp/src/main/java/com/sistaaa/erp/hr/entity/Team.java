package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("teams")
public class Team extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String teamCode;
    private String teamName;
    private Long deptId;
    private Long leaderId;
    private Integer status;
    private String remark;
}
