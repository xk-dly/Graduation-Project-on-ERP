package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PositionVO {
    private Long id;
    private String recordId;
    private String positionCode;
    private String positionName;
    private String positionLevel;
    private BigDecimal baseHourRate;
    private String workScope;
    private Long deptId;
    private String deptName;
    private Integer status;
    private String remark;
}
