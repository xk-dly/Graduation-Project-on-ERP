package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProductionReportVO {
    private Long id;
    private String recordId;
    private String reportNo;
    private Long workOrderId;
    private String orderNo;
    private String productName;
    private Long processId;
    private String processName;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private Long equipmentId;
    private String equipmentName;
    private LocalDate reportDate;
    private BigDecimal goodQuantity;
    private BigDecimal badQuantity;
    private BigDecimal workHours;
    private BigDecimal hourRate;
    private BigDecimal laborCost;
    private String remark;
    private LocalDateTime createdAt;
}
