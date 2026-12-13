package com.sistaaa.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReceivableDTO {
    private String receivableNo;

    @NotNull(message = "销售订单不能为空")
    private Long salesOrderId;

    @NotNull(message = "客户不能为空")
    private Long customerId;

    @NotNull(message = "应收金额不能为空")
    @DecimalMin(value = "0.01", message = "应收金额必须大于 0")
    private BigDecimal amount;

    private LocalDate dueDate;
    private Long deptId;
    private String remark;
}
