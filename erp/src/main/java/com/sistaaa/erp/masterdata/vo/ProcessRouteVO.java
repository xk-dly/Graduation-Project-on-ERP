package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProcessRouteVO {
    private Long id;
    private String recordId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private Long bomId;
    private String bomCode;
    private Long processId;
    private String processName;
    private Integer sequenceNo;
    private BigDecimal standardHours;
    private Long workCenterId;
    private String workCenterName;
    private String remark;
}
