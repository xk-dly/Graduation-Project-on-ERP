package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AttendanceDTO {
    @NotNull(message = "员工不能为空")
    private Long employeeId;

    private Long scheduleId;

    @NotNull(message = "工作日期不能为空")
    private LocalDate workDate;

    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private BigDecimal actualHours;
    private BigDecimal overtimeHours;
    private Integer status = 1;
    private String remark;
}
