package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class ShiftDTO {
    @NotBlank(message = "班次编码不能为空")
    private String shiftCode;

    @NotBlank(message = "班次名称不能为空")
    private String shiftName;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    private Integer restMinutes = 0;
    private Integer isCrossDay = 0;
    private Integer status = 1;
    private String remark;
}
