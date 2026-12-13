package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDTO {
    private Long id;

    @NotNull(message = "物料不能为空")
    private Long itemId;

    @NotNull(message = "订购数量不能为空")
    @DecimalMin(value = "0.0001", message = "订购数量必须大于 0")
    private BigDecimal quantity;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0", message = "单价不能为负数")
    private BigDecimal unitPrice;

    private String remark;
}
