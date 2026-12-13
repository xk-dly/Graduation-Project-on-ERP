package com.sistaaa.erp.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundItemDTO {
    private Long id;

    @NotNull(message = "物料不能为空")
    private Long itemId;

    @NotNull(message = "库位不能为空")
    private Long locationId;

    private String batchNo;

    @NotNull(message = "出库数量不能为空")
    @DecimalMin(value = "0.0001", message = "出库数量必须大于 0")
    private BigDecimal quantity;

    private BigDecimal unitCost;
    private String remark;
}
