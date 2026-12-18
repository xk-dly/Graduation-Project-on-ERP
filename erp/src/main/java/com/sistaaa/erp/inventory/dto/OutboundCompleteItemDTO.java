package com.sistaaa.erp.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundCompleteItemDTO {
    @NotNull(message = "出库明细不能为空")
    private Long outboundItemId;

    @NotNull(message = "本次实出数量不能为空")
    private BigDecimal quantity;
}
