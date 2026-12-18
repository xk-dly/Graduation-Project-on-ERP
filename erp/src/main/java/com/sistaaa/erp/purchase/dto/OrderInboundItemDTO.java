package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderInboundItemDTO {
    @NotNull(message = "采购明细不能为空")
    private Long poItemId;

    @NotNull(message = "本次入库数量不能为空")
    private BigDecimal quantity;

    private String remark;
}
