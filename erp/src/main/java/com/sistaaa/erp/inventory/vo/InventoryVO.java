package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private Long warehouseId;
    private String warehouseName;
    private Long locationId;
    private String locationCode;
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal reservedQuantity;
    private BigDecimal availableQuantity;
    private BigDecimal safetyStock;
    private Boolean alert;
}
