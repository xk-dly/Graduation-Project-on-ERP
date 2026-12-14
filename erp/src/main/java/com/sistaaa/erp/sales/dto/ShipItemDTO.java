package com.sistaaa.erp.sales.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShipItemDTO {
    @NotNull(message = "物料不能为空")
    private Long itemId;

    @NotNull(message = "发货数量不能为空")
    @DecimalMin(value = "0.0001", message = "发货数量必须大于 0")
    private BigDecimal quantity;
}
