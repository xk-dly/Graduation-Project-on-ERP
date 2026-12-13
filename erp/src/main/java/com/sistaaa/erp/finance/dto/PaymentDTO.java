package com.sistaaa.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PaymentDTO {
    @NotNull(message = "收付款类型不能为空")
    private Integer paymentType;

    private Long receivableId;
    private Long payableId;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;

    private String paymentMethod;
    private LocalDate paymentDate;
    private Long operatorId;
    private String referenceNo;
    private String remark;
}
