package com.sistaaa.erp.sales.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SalesQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long customerId;
    private LocalDate startDate;
    private LocalDate endDate;
}
