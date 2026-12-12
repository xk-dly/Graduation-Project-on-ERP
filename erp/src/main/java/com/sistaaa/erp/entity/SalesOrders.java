package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 销售订单表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("sales_orders")
public class SalesOrders implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 销售订单 ID
     */
    @TableId(value = "order_id", type = IdType.AUTO)
    private Integer orderId;

    /**
     * 销售单号
     */
    private String orderNo;

    /**
     * 客户 ID
     */
    private Integer customerId;

    /**
     * 下单日期
     */
    private LocalDateTime orderDate;

    /**
     * 预计发货日期
     */
    private LocalDateTime expectedDate;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态：0-待确认 1-已确认 2-已发货 3-已完成 4-已取消
     */
    private Byte status;

    /**
     * 操作员 ID
     */
    private Integer operatorId;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
