package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RequisitionVO {
    private Long id;
    private String recordId;
    private String requisitionNo;
    private Long deptId;
    private String deptName;
    private Long applicantId;
    private String applicantName;
    private LocalDate applyDate;
    private LocalDate requiredDate;
    private Integer status;
    private String statusText;
    private Long auditedBy;
    private String auditedByName;
    private LocalDateTime auditedAt;
    private String auditRemark;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private BigDecimal totalAmount;
    private List<RequisitionItemVO> items;
}
