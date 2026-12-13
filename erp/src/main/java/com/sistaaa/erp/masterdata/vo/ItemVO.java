package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ItemVO {
    private Long id;
    private String recordId;
    private String itemCode;
    private String itemName;
    private Long categoryId;
    private String categoryName;
    private Integer itemType;
    private String specification;
    private String unit;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private BigDecimal safetyStock;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
