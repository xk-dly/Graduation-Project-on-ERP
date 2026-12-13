package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FinanceCategoryVO {
    private String category;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
}
