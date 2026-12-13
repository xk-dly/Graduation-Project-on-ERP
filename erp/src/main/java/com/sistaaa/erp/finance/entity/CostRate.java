package com.sistaaa.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cost_rates")
public class CostRate extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String rateCode;
    private String rateName;
    private Integer rateType;
    private BigDecimal rateValue;
    private String unit;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private Integer status;
    private String remark;
}
