package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundItemVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private Long locationId;
    private String locationCode;
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal shippedQuantity;
    private BigDecimal remainingQuantity;
    private BigDecimal unitCost;
    private BigDecimal amount;
    private String remark;
}
