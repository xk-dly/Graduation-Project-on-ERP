package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 每日生产报表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("production_reports")
public class ProductionReports implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报表 ID
     */
    @TableId(value = "report_id", type = IdType.AUTO)
    private Integer reportId;

    /**
     * 报表日期
     */
    private LocalDate reportDate;

    /**
     * 总工单数
     */
    private Integer totalOrders;

    /**
     * 已完成工单数
     */
    private Integer completedOrders;

    /**
     * 总产量
     */
    private Integer totalProduction;

    /**
     * 材料成本
     */
    private BigDecimal totalMaterialCost;

    /**
     * 人工成本
     */
    private BigDecimal totalLaborCost;

    /**
     * 设备损耗成本
     */
    private BigDecimal totalEquipmentCost;

    /**
     * 总成本
     */
    private BigDecimal totalCost;

    private LocalDateTime createdAt;
}
