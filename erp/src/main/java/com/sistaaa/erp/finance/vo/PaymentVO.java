package com.sistaaa.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PaymentVO {
    private Long id;
    private String recordId;
    private String paymentNo;
    private Integer paymentType;
    private String paymentTypeText;
    private Long receivableId;
    private String receivableNo;
    private Long payableId;
    private String payableNo;
    private BigDecimal amount;
    private String paymentMethod;
    private LocalDate paymentDate;
    private Long operatorId;
    private String operatorName;
    private String referenceNo;
    private String remark;
    private LocalDateTime createdAt;
}
