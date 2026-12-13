package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PositionDTO {
    @NotBlank(message = "职位编码不能为空")
    private String positionCode;

    @NotBlank(message = "职位名称不能为空")
    private String positionName;

    private String positionLevel;
    private BigDecimal baseHourRate;
    private String workScope;
    private Long deptId;
    private Integer status = 1;
    private String remark;
}
