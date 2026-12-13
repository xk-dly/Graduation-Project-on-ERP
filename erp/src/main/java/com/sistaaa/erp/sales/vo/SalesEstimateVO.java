package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SalesEstimateVO {
    private BigDecimal revenue;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal estimatedCost;
    private BigDecimal grossProfit;
    private BigDecimal grossMarginRate;
    private List<SalesEstimateLineVO> lines;
}
