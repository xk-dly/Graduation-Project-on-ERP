package com.sistaaa.erp.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("stock_movements")
public class StockMovement {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long itemId;
    private Long warehouseId;
    private Long locationId;
    private String batchNo;
    private Integer movementType;
    private BigDecimal quantity;
    private BigDecimal beforeQuantity;
    private BigDecimal afterQuantity;
    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private String referenceType;
    private Long referenceId;
    private String referenceNo;
    private Long operatorId;
    private String remark;
    private LocalDateTime createdAt;
}
