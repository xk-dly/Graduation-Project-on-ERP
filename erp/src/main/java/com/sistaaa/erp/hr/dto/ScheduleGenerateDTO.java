package com.sistaaa.erp.hr.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ScheduleGenerateDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long deptId;
    private List<Long> workOrderIds;
}
