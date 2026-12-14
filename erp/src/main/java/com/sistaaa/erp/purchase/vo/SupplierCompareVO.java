package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SupplierCompareVO {
    private Long supplierId;
    private String supplierName;
    private BigDecimal price;
    private String currency;
    private LocalDate effectiveDate;
    private Boolean lowest;
}
