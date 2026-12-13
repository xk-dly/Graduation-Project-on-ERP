package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SupplierDTO {
    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;

    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String paymentTerms;
    private Integer status = 1;
    private String remark;
}
