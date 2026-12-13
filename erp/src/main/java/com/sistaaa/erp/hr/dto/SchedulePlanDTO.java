package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SchedulePlanDTO {
    private String planCode;
    private String planName;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    private Long deptId;
    private Integer status = 0;
    private String remark;
    private List<ScheduleDetailDTO> details;
}
