package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkOrderProgressVO {
    private Long workOrderId;
    private String orderNo;
    private Long productId;
    private String productName;
    private BigDecimal plannedQuantity;
    private BigDecimal completedQuantity;
    private BigDecimal progressPct;
    private BigDecimal goodQuantity;
    private BigDecimal badQuantity;
    private BigDecimal workHours;
    private Integer status;
}
