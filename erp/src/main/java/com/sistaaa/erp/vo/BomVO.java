package com.sistaaa.erp.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BomVO {

    private Integer bomId;
    private Integer productId;
    private String productName;
    private String productCode;
    private String ItemName;
    private String productClass;
    private String productSpecification;
    private BigDecimal output;
    private String outputUnit;

    private LocalDateTime created_at;
    private LocalDateTime updated_at;
}
