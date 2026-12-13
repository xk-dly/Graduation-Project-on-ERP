package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WarehouseLocationDTO {
    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotBlank(message = "库位编码不能为空")
    private String locationCode;

    @NotBlank(message = "库位名称不能为空")
    private String locationName;

    private String zone;
    private Integer status = 1;
    private String remark;
}
