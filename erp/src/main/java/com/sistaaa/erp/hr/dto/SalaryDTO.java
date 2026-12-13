package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalaryDTO {
    @NotNull(message = "员工不能为空")
    private Long employeeId;

    @NotNull(message = "工资月份不能为空")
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
    private Integer status = 0;
    private String remark;
}
