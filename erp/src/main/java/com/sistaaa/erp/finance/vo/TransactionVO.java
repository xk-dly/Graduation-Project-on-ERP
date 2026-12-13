package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransactionVO {
    private Long id;
    private String recordId;
    private String transactionNo;
    private Integer transactionType;
    private String transactionTypeText;
    private String category;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private String relatedType;
    private Long relatedId;
    private Long paymentRecordId;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
}
