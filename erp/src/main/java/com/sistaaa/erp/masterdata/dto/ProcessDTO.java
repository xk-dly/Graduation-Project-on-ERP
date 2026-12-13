package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProcessDTO {
    @NotBlank(message = "工序编码不能为空")
    private String processCode;

    @NotBlank(message = "工序名称不能为空")
    private String processName;

    @NotNull(message = "工序类型不能为空")
    private Integer processType;

    private BigDecimal standardHours;
    private String machineType;
    private Long workCenterId;
    private String description;
    private Integer status = 1;
}
