package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesShortageVO {
    private Long salesOrderId;
    private String salesOrderNo;
    private Long customerId;
    private String customerName;
    private LocalDate expectedDate;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal orderQuantity;
    private BigDecimal shippedQuantity;
    private BigDecimal orderedRemaining;
    private BigDecimal availableStock;
    private BigDecimal inProductionQuantity;
    private BigDecimal suggestedQuantity;
}
