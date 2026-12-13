package com.sistaaa.erp.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OutboundDTO {
    private String outboundNo;

    @NotNull(message = "出库类型不能为空")
    private Integer outboundType;

    @NotNull(message = "出库仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "出库日期不能为空")
    private LocalDate outboundDate;

    private Long deptId;
    private Long operatorId;
    private Long sourceOrderId;
    private String sourceOrderNo;
    private String remark;

    @Valid
    @NotEmpty(message = "出库单至少需要一条明细")
    private List<OutboundItemDTO> items;
}
