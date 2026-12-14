package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AgingBucketVO {
    private String label;
    private BigDecimal amount;
    private long count;
}
