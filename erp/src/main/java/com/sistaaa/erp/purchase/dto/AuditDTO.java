package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditDTO {
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String remark;

    /** 采购申请审批通过时可直接转采购订单：供应商与是否转单标记。 */
    private Long supplierId;
    private Boolean createOrder;
}
