package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ScheduleDetailDTO {
    @NotNull(message = "员工不能为空")
    private Long employeeId;

    @NotNull(message = "班次不能为空")
    private Long shiftId;

    private Long workOrderId;

    @NotNull(message = "排班日期不能为空")
    private LocalDate scheduleDate;

    private BigDecimal plannedHours;
    private String remark;
}
