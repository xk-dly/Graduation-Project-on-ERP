package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderChangeVO {
    private Long id;
    private String recordId;
    private Long orderId;
    private String orderNo;
    private String changeNo;
    private Integer changeType;
    private String changeTypeText;
    private String beforeData;
    private String afterData;
    private String changeReason;
    private Integer status;
    private String statusText;
    private Long auditedBy;
    private String auditedByName;
    private LocalDateTime auditedAt;
    private String auditRemark;
    private LocalDateTime createdAt;
}
