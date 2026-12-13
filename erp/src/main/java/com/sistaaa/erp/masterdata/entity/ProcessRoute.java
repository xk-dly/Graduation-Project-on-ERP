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
@TableName("process_route")
public class ProcessRoute extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long itemId;
    private Long bomId;
    private Long processId;
    private Integer sequenceNo;
    private BigDecimal standardHours;
    private Long workCenterId;
    private String remark;
}
