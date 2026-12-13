package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkOrderMaterialVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal requiredQuantity;
    private BigDecimal issuedQuantity;
    private BigDecimal consumedQuantity;
    private BigDecimal lossQuantity;
    private BigDecimal unitCost;
    private BigDecimal amount;
    private BigDecimal availableQuantity;
    private Boolean shortage;
    private String remark;
}
