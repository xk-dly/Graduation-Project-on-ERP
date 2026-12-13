package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductionOverviewVO {
    private long totalOrders;
    private BigDecimal totalPlanned;
    private BigDecimal totalCompleted;
    private long draft;
    private long released;
    private long producing;
    private long completed;
    private long cancelled;
}
