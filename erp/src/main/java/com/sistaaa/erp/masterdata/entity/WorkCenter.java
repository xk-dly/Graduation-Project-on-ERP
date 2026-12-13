package com.sistaaa.erp.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_centers")
public class WorkCenter extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String centerCode;
    private String centerName;
    private Long deptId;
    private Integer centerType;
    private BigDecimal capacityPerDay;
    private BigDecimal machineHourRate;
    private Integer status;
    private String remark;
}
