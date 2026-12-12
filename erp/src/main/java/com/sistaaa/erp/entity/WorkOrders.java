package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 生产工单表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("work_orders")
public class WorkOrders implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单 ID
     */
    @TableId(value = "order_id", type = IdType.AUTO)
    private Integer orderId;

    /**
     * 工单号
     */
    private String orderNo;

    /**
     * 产品 ID（父件）
     */
    private Integer productId;

    /**
     * 计划产量
     */
    private Integer quantity;

    /**
     * 计划开始日期
     */
    private LocalDate plannedStartDate;

    /**
     * 计划结束日期
     */
    private LocalDate plannedEndDate;

    /**
     * 实际开始日期
     */
    private LocalDate actualStartDate;

    /**
     * 实际结束日期
     */
    private LocalDate actualEndDate;

    /**
     * 状态：0-待生产 1-生产中 2-已完成 3-已取消
     */
    private Byte status;

    /**
     * 优先级：1-普通 2-紧急
     */
    private Byte priority;

    /**
     * 备注
     */
    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
