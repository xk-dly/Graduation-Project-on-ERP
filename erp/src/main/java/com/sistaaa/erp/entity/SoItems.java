package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 销售订单明细表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("so_items")
public class SoItems implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 销售明细 ID
     */
    @TableId(value = "so_item_id", type = IdType.AUTO)
    private Integer soItemId;

    /**
     * 销售订单 ID
     */
    private Integer orderId;

    /**
     * 物料 ID
     */
    private Integer itemId;

    /**
     * 订购数量
     */
    private Integer quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal amount;

    /**
     * 已发数量
     */
    private Integer shippedQuantity;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;
}
