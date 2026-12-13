package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmployeeOutputVO {
    private String name;
    private BigDecimal hours;
    private BigDecimal quantity;
}
