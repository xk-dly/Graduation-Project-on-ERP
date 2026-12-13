package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

@Data
public class SupplierVO {
    private Long id;
    private String recordId;
    private String supplierCode;
    private String supplierName;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String paymentTerms;
    private Integer status;
    private String remark;
}
