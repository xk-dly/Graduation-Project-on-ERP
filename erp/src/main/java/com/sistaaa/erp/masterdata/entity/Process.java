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
@TableName("process")
public class Process extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String processCode;
    private String processName;
    private Integer processType;
    private BigDecimal standardHours;
    private String machineType;
    private Long workCenterId;
    private String description;
    private Integer status;
}
