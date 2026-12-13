package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ScheduleDetailVO {
    private Long id;
    private Long planId;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private Long shiftId;
    private String shiftName;
    private Long workOrderId;
    private String workOrderNo;
    private LocalDate scheduleDate;
    private BigDecimal plannedHours;
    private Integer status;
    private String remark;
}

