package com.sistaaa.erp.production.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class WorkOrderDTO {
    private String orderNo;

    @NotNull(message = "产品不能为空")
    private Long productId;

    private Long bomId;
    private Long salesOrderId;

    @NotNull(message = "计划产量不能为空")
    @DecimalMin(value = "0.0001", message = "计划产量必须大于 0")
    private BigDecimal quantity;

    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private Integer priority;
    private Long deptId;
    private Long operatorId;
    private String remark;
}
