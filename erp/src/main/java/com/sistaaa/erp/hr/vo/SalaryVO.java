package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalaryVO {
    private Long id;
    private String recordId;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private LocalDate salaryMonth;
    private BigDecimal baseSalary;
    private BigDecimal workHours;
    private BigDecimal hourRate;
    private BigDecimal pieceAmount;
    private BigDecimal overtimeAmount;
    private BigDecimal bonus;
    private BigDecimal deduction;
    private BigDecimal tax;
    private BigDecimal actualAmount;
    private Integer status;
    private String remark;
}
