package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 生产工单明细表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("wo_items")
public class WoItems implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单明细 ID
     */
    @TableId(value = "wo_item_id", type = IdType.AUTO)
    private Integer woItemId;

    /**
     * 生产工单 ID
     */
    private Integer orderId;

    /**
     * 子件物料 ID
     */
    private Integer itemId;

    /**
     * 需求数量
     */
    private Integer quantity;

    /**
     * 已消耗数量
     */
    private Integer consumedQuantity;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;
}
