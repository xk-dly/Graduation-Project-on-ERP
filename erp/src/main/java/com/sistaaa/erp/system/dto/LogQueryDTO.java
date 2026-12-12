package com.sistaaa.erp.system.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class LogQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private Integer logType;
    private String keyword;
    private LocalDate startDate;
    private LocalDate endDate;
}
