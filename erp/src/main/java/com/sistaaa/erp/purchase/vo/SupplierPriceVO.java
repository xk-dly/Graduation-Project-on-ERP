package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SupplierPriceVO {
    private Long id;
    private String recordId;
    private Long supplierId;
    private String supplierName;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private BigDecimal price;
    private String currency;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private Integer sourceType;
    private String sourceTypeText;
    private Long orderId;
    private String orderNo;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
