package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WarehouseVO {
    private Long id;
    private String recordId;
    private String warehouseCode;
    private String warehouseName;
    private String location;
    private Long managerId;
    private BigDecimal capacity;
    private Integer status;
    private String remark;
}
