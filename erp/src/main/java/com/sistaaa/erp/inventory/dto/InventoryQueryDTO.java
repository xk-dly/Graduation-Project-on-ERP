package com.sistaaa.erp.inventory.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class InventoryQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Long itemId;
    private Long warehouseId;
    private Long locationId;
    private Integer status;
    private Integer type;
    private Integer movementType;
    private Boolean alertOnly;
    private LocalDate startDate;
    private LocalDate endDate;
}
