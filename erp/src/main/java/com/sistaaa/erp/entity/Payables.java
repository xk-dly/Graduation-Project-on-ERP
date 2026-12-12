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
 * 应付账款表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
public class Payables implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 应付 ID
     */
    @TableId(value = "payable_id", type = IdType.AUTO)
    private Integer payableId;

    /**
     * 采购订单 ID
     */
    private Integer orderId;

    /**
     * 供应商 ID
     */
    private Integer supplierId;

    /**
     * 应付金额
     */
    private BigDecimal amount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应付余额
     */
    private BigDecimal balanceAmount;

    /**
     * 到期日期
     */
    private LocalDate dueDate;

    /**
     * 状态：0-未付 1-部分支付 2-已付清
     */
    private Byte paymentStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
