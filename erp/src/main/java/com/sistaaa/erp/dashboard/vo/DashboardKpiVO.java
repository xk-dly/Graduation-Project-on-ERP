package com.sistaaa.erp.dashboard.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardKpiVO {
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
    private BigDecimal receivableBalance;
    private BigDecimal payableBalance;
    private long inventoryAlertCount;
    private long workOrderInProgress;
    private long pendingTotal;
}
