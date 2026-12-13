package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SchedulePlanVO {
    private Long id;
    private String recordId;
    private String planCode;
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long deptId;
    private String deptName;
    private Integer status;
    private String remark;
    private Long detailCount;
    private List<ScheduleDetailVO> details;
}
