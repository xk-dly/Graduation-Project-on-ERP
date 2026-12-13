package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesOrderCostVO {
    private Long id;
    private Long salesOrderId;
    private String salesOrderNo;
    private String customerName;
    private BigDecimal revenueAmount;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal overheadCost;
    private BigDecimal totalCost;
    private BigDecimal grossProfit;
    private BigDecimal grossMarginRate;
    private LocalDate calcDate;
    private String remark;
}
