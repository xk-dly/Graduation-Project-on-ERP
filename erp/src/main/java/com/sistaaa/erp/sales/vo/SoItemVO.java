package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SoItemVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private BigDecimal shippedQuantity;
    private String remark;
}
