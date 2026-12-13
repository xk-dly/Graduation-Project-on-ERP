package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkOrderVO {
    private Long id;
    private String recordId;
    private String orderNo;
    private Long productId;
    private String productCode;
    private String productName;
    private String unit;
    private Long bomId;
    private String bomCode;
    private Long salesOrderId;
    private BigDecimal quantity;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Integer status;
    private String statusText;
    private Integer priority;
    private String priorityText;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
    private BigDecimal completedQuantity;
    private BigDecimal goodQuantity;
    private BigDecimal badQuantity;
    private BigDecimal workHours;
    private BigDecimal progressPct;
    private List<WorkOrderMaterialVO> materials;
}
