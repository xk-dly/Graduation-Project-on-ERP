package com.sistaaa.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PayableDTO {
    private String payableNo;

    @NotNull(message = "采购订单不能为空")
    private Long purchaseOrderId;

    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    @NotNull(message = "应付金额不能为空")
    @DecimalMin(value = "0.01", message = "应付金额必须大于 0")
    private BigDecimal amount;

    private LocalDate dueDate;
    private Long deptId;
    private String remark;
}
