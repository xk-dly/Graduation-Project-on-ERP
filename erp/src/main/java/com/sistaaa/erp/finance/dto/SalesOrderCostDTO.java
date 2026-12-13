package com.sistaaa.erp.finance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesOrderCostDTO {
    @NotNull(message = "销售订单不能为空")
    private Long salesOrderId;

    private BigDecimal revenueAmount;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal overheadCost;
    private LocalDate calcDate;
    private String remark;
}
