package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReceivableVO {
    private Long id;
    private String recordId;
    private String receivableNo;
    private Long salesOrderId;
    private String salesOrderNo;
    private Long customerId;
    private String customerName;
    private BigDecimal amount;
    private BigDecimal receivedAmount;
    private BigDecimal balanceAmount;
    private LocalDate dueDate;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private String remark;
    private LocalDateTime createdAt;
}
