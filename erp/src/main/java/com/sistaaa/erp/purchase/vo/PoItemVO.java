package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PoItemVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private BigDecimal receivedQuantity;
    private String remark;
}
