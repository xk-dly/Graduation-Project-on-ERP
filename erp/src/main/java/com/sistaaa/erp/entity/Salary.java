package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 工资表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
public class Salary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工资 ID
     */
    @TableId(value = "salary_id", type = IdType.AUTO)
    private Integer salaryId;

    /**
     * 员工 ID
     */
    private Integer employeeId;

    /**
     * 工资月份
     */
    private LocalDate salaryDate;

    /**
     * 基本工资
     */
    private BigDecimal baseSalary;

    /**
     * 奖金
     */
    private BigDecimal bonus;

    /**
     * 扣款
     */
    private BigDecimal deduction;

    /**
     * 个税
     */
    private BigDecimal tax;

    /**
     * 实发金额
     */
    private BigDecimal actualAmount;

    /**
     * 状态：0-未发放 1-已发放
     */
    private Byte status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
