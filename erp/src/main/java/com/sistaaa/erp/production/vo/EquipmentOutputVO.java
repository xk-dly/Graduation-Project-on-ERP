package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EquipmentOutputVO {
    private String name;
    private BigDecimal quantity;
    private BigDecimal hours;
}
