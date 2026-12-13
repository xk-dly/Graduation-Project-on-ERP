package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WarehouseDTO {
    @NotBlank(message = "仓库编码不能为空")
    private String warehouseCode;

    @NotBlank(message = "仓库名称不能为空")
    private String warehouseName;

    private String location;
    private Long managerId;
    private BigDecimal capacity;
    private Integer status = 1;
    private String remark;
}
