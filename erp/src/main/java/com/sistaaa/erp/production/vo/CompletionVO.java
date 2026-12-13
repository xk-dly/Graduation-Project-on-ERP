package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CompletionVO {
    private Long id;
    private String recordId;
    private String completionNo;
    private Long workOrderId;
    private String orderNo;
    private Long productId;
    private String productCode;
    private String productName;
    private String unit;
    private Long warehouseId;
    private String warehouseName;
    private Long locationId;
    private String locationCode;
    private BigDecimal quantity;
    private BigDecimal qualifiedQuantity;
    private LocalDate completionDate;
    private Long inboundOrderId;
    private String remark;
    private LocalDateTime createdAt;
}
