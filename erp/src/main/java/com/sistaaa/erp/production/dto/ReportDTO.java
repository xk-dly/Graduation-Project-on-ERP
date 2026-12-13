package com.sistaaa.erp.production.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReportDTO {
    private String reportNo;

    @NotNull(message = "生产工单不能为空")
    private Long workOrderId;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotNull(message = "报工员工不能为空")
    private Long employeeId;

    private Long equipmentId;

    @NotNull(message = "报工日期不能为空")
    private LocalDate reportDate;

    private BigDecimal goodQuantity;
    private BigDecimal badQuantity;
    private BigDecimal workHours;
    private BigDecimal hourRate;
    private String remark;
}
