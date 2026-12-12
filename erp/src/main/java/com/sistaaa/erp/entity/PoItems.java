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
 * 采购订单明细表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("po_items")
public class PoItems implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 采购明细 ID
     */
    @TableId(value = "po_item_id", type = IdType.AUTO)
    private Integer poItemId;

    /**
     * 采购订单 ID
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
     * 已收数量
     */
    private Integer receivedQuantity;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;
}
