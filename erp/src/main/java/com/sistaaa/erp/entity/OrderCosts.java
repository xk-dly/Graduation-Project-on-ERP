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
 * 订单成本核算表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("order_costs")
public class OrderCosts implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成本 ID
     */
    @TableId(value = "cost_id", type = IdType.AUTO)
    private Integer costId;

    /**
     * 关联订单 ID
     */
    private Integer orderId;

    /**
     * 订单类型：sales-销售 采购
     */
    private String orderType;

    /**
     * 预计成本
     */
    private BigDecimal estimatedCost;

    /**
     * 实际成本
     */
    private BigDecimal actualCost;

    /**
     * 材料成本
     */
    private BigDecimal materialCost;

    /**
     * 人工成本
     */
    private BigDecimal laborCost;

    /**
     * 设备损耗成本
     */
    private BigDecimal equipmentCost;

    /**
     * 间接费用
     */
    private BigDecimal overheadCost;

    /**
     * 利润率%
     */
    private BigDecimal profitMargin;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
