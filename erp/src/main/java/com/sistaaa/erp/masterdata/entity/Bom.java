package com.sistaaa.erp.masterdata.entity;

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
@TableName("bom")
public class Bom extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String bomCode;
    private Long parentItemId;
    private String version;
    private BigDecimal outputQty;
    private String outputUnit;
    private Integer status;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private String remark;
}
