package com.sistaaa.erp.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CountDTO {
    private String countNo;

    @NotNull(message = "盘点仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "盘点日期不能为空")
    private LocalDate countDate;

    private Long deptId;
    private Long operatorId;
    private String remark;

    @Valid
    private List<CountItemDTO> items;
}
