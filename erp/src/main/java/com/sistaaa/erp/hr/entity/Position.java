package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("positions")
public class Position extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String positionCode;
    private String positionName;
    private String positionLevel;
    private BigDecimal baseHourRate;
    private String workScope;
    private Long deptId;
    private Integer status;
    private String remark;
}
