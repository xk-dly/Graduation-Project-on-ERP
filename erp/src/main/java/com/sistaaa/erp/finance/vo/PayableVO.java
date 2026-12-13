package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PayableVO {
    private Long id;
    private String recordId;
    private String payableNo;
    private Long purchaseOrderId;
    private String purchaseOrderNo;
    private Long supplierId;
    private String supplierName;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;
    private LocalDate dueDate;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private String remark;
    private LocalDateTime createdAt;
}
