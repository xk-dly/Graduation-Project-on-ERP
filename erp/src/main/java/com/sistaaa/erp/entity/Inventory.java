package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实时库存表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
public class Inventory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库存 ID
     */
    @TableId(value = "inventory_id", type = IdType.AUTO)
    private Integer inventoryId;

    /**
     * 物料 ID
     */
    private Integer itemId;

    /**
     * 仓库 ID
     */
    private Integer warehouseId;

    /**
     * 库存数量
     */
    private Integer quantity;

    /**
     * 预留数量
     */
    private Integer reservedQuantity;

    /**
     * 可用数量
     */
    private Integer availableQuantity;

    private LocalDateTime lastUpdatedAt;
}
