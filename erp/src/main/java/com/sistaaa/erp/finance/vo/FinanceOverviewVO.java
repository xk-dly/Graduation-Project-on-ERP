package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FinanceOverviewVO {
    private BigDecimal receivableTotal;
    private BigDecimal receivableBalance;
    private BigDecimal payableTotal;
    private BigDecimal payableBalance;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
}
