package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AttendanceVO {
    private Long id;
    private String recordId;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private Long scheduleId;
    private LocalDate workDate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private BigDecimal actualHours;
    private BigDecimal overtimeHours;
    private Integer status;
    private String remark;
}
