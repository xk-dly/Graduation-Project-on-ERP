package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CustomerVO {
    private Long id;
    private String recordId;
    private String customerCode;
    private String customerName;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private BigDecimal creditLimit;
    private Integer status;
    private String remark;
}
