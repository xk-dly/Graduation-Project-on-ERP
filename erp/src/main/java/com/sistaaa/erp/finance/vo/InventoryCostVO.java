package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InventoryCostVO {
    private Long id;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private Long warehouseId;
    private String warehouseName;
    private BigDecimal quantity;
    private BigDecimal avgCost;
    private BigDecimal totalCost;
    private LocalDate lastCalcDate;
}
