package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalesEstimateLineVO {
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal revenue;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal estimatedCost;
    private BigDecimal grossProfit;
    private BigDecimal grossMarginRate;
    private String bomCode;
    private Boolean hasBom;
    private String note;
}
