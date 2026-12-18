package com.sistaaa.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderInboundDTO {
    @NotNull(message = "入库仓库不能为空")
    private Long warehouseId;

    private LocalDate inboundDate;

    private Long receiverId;

    private String remark;

    @Valid
    @NotEmpty(message = "至少需要一条入库明细")
    private List<OrderInboundItemDTO> items;
}
