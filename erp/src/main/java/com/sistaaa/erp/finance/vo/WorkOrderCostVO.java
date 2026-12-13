package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class WorkOrderCostVO {
    private Long id;
    private Long workOrderId;
    private String orderNo;
    private String productName;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal overheadCost;
    private BigDecimal totalCost;
    private BigDecimal unitCost;
    private BigDecimal completedQuantity;
    private LocalDate calcDate;
    private String remark;
}
