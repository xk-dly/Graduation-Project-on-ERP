package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkCenterVO {
    private Long id;
    private String recordId;
    private String centerCode;
    private String centerName;
    private Long deptId;
    private String deptName;
    private Integer centerType;
    private BigDecimal capacityPerDay;
    private BigDecimal machineHourRate;
    private Integer status;
    private String remark;
}
