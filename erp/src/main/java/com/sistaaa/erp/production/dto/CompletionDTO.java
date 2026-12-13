package com.sistaaa.erp.production.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CompletionDTO {
    private String completionNo;

    @NotNull(message = "生产工单不能为空")
    private Long workOrderId;

    @NotNull(message = "入库仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "入库库位不能为空")
    private Long locationId;

    @NotNull(message = "完工数量不能为空")
    @DecimalMin(value = "0.0001", message = "完工数量必须大于 0")
    private BigDecimal quantity;

    private BigDecimal qualifiedQuantity;

    @NotNull(message = "完工日期不能为空")
    private LocalDate completionDate;

    private String remark;
}
