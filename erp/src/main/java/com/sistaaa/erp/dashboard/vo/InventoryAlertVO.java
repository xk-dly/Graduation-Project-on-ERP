package com.sistaaa.erp.dashboard.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryAlertVO {
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String warehouseName;
    private BigDecimal availableQuantity;
    private BigDecimal safetyStock;
}
