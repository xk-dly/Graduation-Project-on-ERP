package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RequisitionItemDTO {
    private Long id;

    @NotNull(message = "物料不能为空")
    private Long itemId;

    @NotNull(message = "申请数量不能为空")
    @DecimalMin(value = "0.0001", message = "申请数量必须大于 0")
    private BigDecimal quantity;

    private BigDecimal estimatedPrice;
    private String purpose;
    private String remark;
}
