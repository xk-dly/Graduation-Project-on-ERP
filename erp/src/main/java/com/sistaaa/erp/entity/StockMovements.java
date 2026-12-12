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
 * 库存流水表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("stock_movements")
public class StockMovements implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 流水 ID
     */
    @TableId(value = "movement_id", type = IdType.AUTO)
    private Integer movementId;

    /**
     * 物料 ID
     */
    private Integer itemId;

    /**
     * 仓库 ID
     */
    private Integer warehouseId;

    /**
     * 类型：1-入库 2-出库 3-调整
     */
    private Byte movementType;

    /**
     * 变动数量
     */
    private Integer quantity;

    /**
     * 变动前数量
     */
    private Integer beforeQuantity;

    /**
     * 变动后数量
     */
    private Integer afterQuantity;

    /**
     * 关联单类型
     */
    private String referenceType;

    /**
     * 关联单 ID
     */
    private Integer referenceId;

    /**
     * 操作人 ID
     */
    private Integer operatorId;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;
}
