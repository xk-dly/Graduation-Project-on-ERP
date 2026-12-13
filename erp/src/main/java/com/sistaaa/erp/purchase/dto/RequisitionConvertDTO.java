package com.sistaaa.erp.purchase.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RequisitionConvertDTO {
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    private LocalDate orderDate;
    private LocalDate expectedDate;
    private String remark;
}
