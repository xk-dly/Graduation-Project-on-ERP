package com.sistaaa.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RequisitionDTO {
    private String requisitionNo;

    private Long deptId;
    private Long applicantId;

    @NotNull(message = "申请日期不能为空")
    private LocalDate applyDate;

    private LocalDate requiredDate;
    private String remark;

    @Valid
    @NotEmpty(message = "采购申请至少需要一条明细")
    private List<RequisitionItemDTO> items;
}
