package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProcessRouteDTO {
    @NotNull(message = "产品不能为空")
    private Long itemId;

    private Long bomId;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotNull(message = "工序顺序不能为空")
    private Integer sequenceNo;

    private BigDecimal standardHours;
    private Long workCenterId;
    private String remark;
}
