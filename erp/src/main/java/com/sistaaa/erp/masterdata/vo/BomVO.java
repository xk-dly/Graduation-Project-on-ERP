package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BomVO {
    private Long id;
    private String recordId;
    private String bomCode;
    private Long parentItemId;
    private String parentItemCode;
    private String parentItemName;
    private String version;
    private BigDecimal outputQty;
    private String outputUnit;
    private Integer status;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private String remark;
    private LocalDateTime createdAt;
    private List<BomItemVO> items;
}
