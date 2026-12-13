package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductionDailyVO {
    private LocalDate reportDate;
    private BigDecimal goodQuantity;
    private BigDecimal badQuantity;
    private BigDecimal workHours;
    private BigDecimal laborCost;
}
