package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ReceivableAgingVO {
    private BigDecimal total;
    private List<AgingBucketVO> buckets;
}
