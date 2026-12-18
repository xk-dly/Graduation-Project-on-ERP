package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PurchaseOrderVO {
    private Long id;
    private String recordId;
    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private Long requisitionId;
    private String requisitionNo;
    private LocalDate orderDate;
    private LocalDate expectedDate;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private Long auditedBy;
    private String auditedByName;
    private LocalDateTime auditedAt;
    private String auditRemark;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private BigDecimal inboundAmount;
    private Boolean canGeneratePayable;
    private Long payableId;
    private BigDecimal payableAmount;
    private BigDecimal payablePaidAmount;
    private List<PoItemVO> items;
    private List<OrderChangeVO> changes;
}
