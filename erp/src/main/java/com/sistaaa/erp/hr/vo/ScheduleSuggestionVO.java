package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ScheduleSuggestionVO {
    private Long workOrderId;
    private String workOrderNo;
    private Long employeeId;
    private String employeeName;
    private Long shiftId;
    private String shiftName;
    private LocalDate scheduleDate;
    private BigDecimal plannedHours;
    private Boolean conflict;
    private String conflictReason;
    private String matchNote;
}
