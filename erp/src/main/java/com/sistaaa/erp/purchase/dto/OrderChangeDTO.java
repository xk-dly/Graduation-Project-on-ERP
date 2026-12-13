package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderChangeDTO {
    @NotNull(message = "采购订单不能为空")
    private Long orderId;

    @NotNull(message = "变更类型不能为空")
    private Integer changeType;

    private String beforeData;
    private String afterData;
    private String changeReason;
}
