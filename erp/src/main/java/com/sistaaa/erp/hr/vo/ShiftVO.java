package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.time.LocalTime;

@Data
public class ShiftVO {
    private Long id;
    private String recordId;
    private String shiftCode;
    private String shiftName;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer restMinutes;
    private Integer isCrossDay;
    private Integer status;
    private String remark;
}
