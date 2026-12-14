package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalesProfitTrendVO {
    private String period;
    private BigDecimal revenue;
    private BigDecimal estimatedCost;
    private BigDecimal grossProfit;
    private BigDecimal grossMarginRate;
    private long orderCount;
}
