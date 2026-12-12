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
 * 员工生产记录表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("production_log")
public class ProductionLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 生产记录 ID
     */
    @TableId(value = "log_id", type = IdType.AUTO)
    private Integer logId;

    /**
     * 员工 ID
     */
    private Integer employeeId;

    /**
     * 生产工单 ID
     */
    private Integer orderId;

    /**
     * 使用的设备 ID
     */
    private Integer equipmentId;

    /**
     * 生产产品 ID
     */
    private Integer productId;

    /**
     * 产量
     */
    private Integer quantity;

    /**
     * 合格率%
     */
    private BigDecimal qualityRate;

    /**
     * 工作时长（小时）
     */
    private BigDecimal workHours;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;
}
