package com.sistaaa.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ReceiptDTO {
    private String receiptNo;

    @NotNull(message = "采购订单不能为空")
    private Long orderId;

    @NotNull(message = "入库仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "到货日期不能为空")
    private LocalDate receiptDate;

    private Long receiverId;
    private Long deptId;
    private String remark;

    @Valid
    @NotEmpty(message = "到货验收单至少需要一条明细")
    private List<ReceiptItemDTO> items;
}
