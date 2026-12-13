package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsReceiptItemVO {
    private Long id;
    private String recordId;
    private Long poItemId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal receivedQty;
    private BigDecimal qualifiedQty;
    private BigDecimal rejectedQty;
    private String remark;
}
