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
@TableName("warehouses")
public class Warehouse extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String warehouseCode;
    private String warehouseName;
    private String location;
    private Long managerId;
    private BigDecimal capacity;
    private Integer status;
    private String remark;
}
