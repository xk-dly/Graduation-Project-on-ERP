package com.sistaaa.erp.finance.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FinanceQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Integer type;
    private Long customerId;
    private Long supplierId;
    private Long itemId;
    private Long warehouseId;
    private Long salesOrderId;
    private Long purchaseOrderId;
    private LocalDate startDate;
    private LocalDate endDate;
}
