package com.sistaaa.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SalesOrderDTO {
    private String orderNo;

    @NotNull(message = "客户不能为空")
    private Long customerId;

    @NotNull(message = "下单日期不能为空")
    private LocalDate orderDate;

    private LocalDate expectedDate;
    private Long deptId;
    private Long operatorId;
    private String remark;

    @Valid
    @NotEmpty(message = "销售订单至少需要一条明细")
    private List<SoItemDTO> items;
}
