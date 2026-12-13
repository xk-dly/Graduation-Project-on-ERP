package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CountItemVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private Long locationId;
    private String locationCode;
    private String batchNo;
    private BigDecimal bookQuantity;
    private BigDecimal actualQuantity;
    private BigDecimal diffQuantity;
    private BigDecimal unitCost;
    private BigDecimal diffAmount;
    private String remark;
}
