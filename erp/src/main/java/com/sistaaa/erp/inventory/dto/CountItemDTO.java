package com.sistaaa.erp.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CountItemDTO {
    @NotNull(message = "物料不能为空")
    private Long itemId;

    @NotNull(message = "库位不能为空")
    private Long locationId;

    private String batchNo;
    private BigDecimal bookQuantity;

    @NotNull(message = "实盘数量不能为空")
    private BigDecimal actualQuantity;

    private BigDecimal unitCost;
    private String remark;
}
