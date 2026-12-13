package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProcessVO {
    private Long id;
    private String recordId;
    private String processCode;
    private String processName;
    private Integer processType;
    private BigDecimal standardHours;
    private String machineType;
    private Long workCenterId;
    private String workCenterName;
    private String description;
    private Integer status;
    private LocalDateTime createdAt;
}
