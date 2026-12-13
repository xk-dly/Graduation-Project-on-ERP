package com.sistaaa.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionDTO {
    private String transactionNo;

    @NotNull(message = "收支类型不能为空")
    private Integer transactionType;

    @NotBlank(message = "收支类别不能为空")
    private String category;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;

    @NotNull(message = "收支日期不能为空")
    private LocalDate transactionDate;

    private String relatedType;
    private Long relatedId;
    private Long deptId;
    private Long operatorId;
    private String remark;
}
