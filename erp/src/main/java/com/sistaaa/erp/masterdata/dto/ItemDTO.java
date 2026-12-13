package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemDTO {
    @NotBlank(message = "物料编码不能为空")
    private String itemCode;

    @NotBlank(message = "物料名称不能为空")
    private String itemName;

    private Long categoryId;

    @NotNull(message = "物料类型不能为空")
    private Integer itemType;

    private String specification;

    @NotBlank(message = "计量单位不能为空")
    private String unit;

    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private BigDecimal safetyStock;
    private Integer status = 1;
    private String remark;
}
