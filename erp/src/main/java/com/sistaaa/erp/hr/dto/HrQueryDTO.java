package com.sistaaa.erp.hr.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HrQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long deptId;
    private Long positionId;
    private Long employeeId;
    private Long teamId;
    private Long planId;
    private LocalDate startDate;
    private LocalDate endDate;
}
