package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkCenterDTO {
    @NotBlank(message = "工作中心编码不能为空")
    private String centerCode;

    @NotBlank(message = "工作中心名称不能为空")
    private String centerName;

    private Long deptId;
    private Integer centerType = 1;
    private BigDecimal capacityPerDay;
    private BigDecimal machineHourRate;
    private Integer status = 1;
    private String remark;
}
