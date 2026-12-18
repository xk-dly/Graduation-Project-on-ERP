package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundShortageVO {
    private Long warehouseId;
    private String warehouseName;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal remainingDemand;
    private BigDecimal availableQuantity;
    private BigDecimal inTransitQuantity;
    private BigDecimal shortageQuantity;
    private BigDecimal referencePrice;
}
