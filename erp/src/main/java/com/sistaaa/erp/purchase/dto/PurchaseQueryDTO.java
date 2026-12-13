package com.sistaaa.erp.purchase.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PurchaseQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long supplierId;
    private Long deptId;
    private Long applicantId;
    private Long requisitionId;
    private Long orderId;
    private Long warehouseId;
    private Long itemId;
    private LocalDate startDate;
    private LocalDate endDate;
}
