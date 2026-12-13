package com.sistaaa.erp.production.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProductionQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Integer priority;
    private Long productId;
    private Long workOrderId;
    private Long deptId;
    private Long employeeId;
    private Long processId;
    private Long equipmentId;
    private Long workCenterId;
    private LocalDate startDate;
    private LocalDate endDate;
}
