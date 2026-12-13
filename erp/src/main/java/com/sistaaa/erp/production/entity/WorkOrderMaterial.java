package com.sistaaa.erp.production.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_order_materials")
public class WorkOrderMaterial {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private String recordId;

    private Long workOrderId;
    private Long itemId;
    private BigDecimal requiredQuantity;
    private BigDecimal issuedQuantity;
    private BigDecimal consumedQuantity;
    private BigDecimal lossQuantity;
    private BigDecimal unitCost;
    private BigDecimal amount;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
