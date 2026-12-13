package com.sistaaa.erp.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class InboundDTO {
    private String inboundNo;

    @NotNull(message = "入库类型不能为空")
    private Integer inboundType;

    @NotNull(message = "入库仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "入库日期不能为空")
    private LocalDate inboundDate;

    private Long deptId;
    private Long operatorId;
    private Long sourceOrderId;
    private String sourceOrderNo;
    private String remark;

    @Valid
    @NotEmpty(message = "入库单至少需要一条明细")
    private List<InboundItemDTO> items;
}
