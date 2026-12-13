package com.sistaaa.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderDTO {
    private String orderNo;

    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    private Long requisitionId;

    @NotNull(message = "下单日期不能为空")
    private LocalDate orderDate;

    private LocalDate expectedDate;
    private Long deptId;
    private Long operatorId;
    private String remark;

    @Valid
    @NotEmpty(message = "采购订单至少需要一条明细")
    private List<OrderItemDTO> items;
}
