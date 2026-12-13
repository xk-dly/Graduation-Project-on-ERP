package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BomItemDTO {
    @NotNull(message = "子件物料不能为空")
    private Long childItemId;

    @NotNull(message = "用量不能为空")
    private BigDecimal quantity;

    private BigDecimal lossRate;
    private Long processId;
    private Integer sortOrder = 0;
    private String remark;
}
