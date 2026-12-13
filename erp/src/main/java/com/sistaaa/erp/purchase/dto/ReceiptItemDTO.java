package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReceiptItemDTO {
    @NotNull(message = "采购明细不能为空")
    private Long poItemId;

    private Long itemId;

    @NotNull(message = "到货数量不能为空")
    private BigDecimal receivedQty;

    private BigDecimal qualifiedQty;
    private BigDecimal rejectedQty;
    private String remark;
}
