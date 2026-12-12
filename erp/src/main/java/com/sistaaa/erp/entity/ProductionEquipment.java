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
 * 生产工具设备表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("production_equipment")
public class ProductionEquipment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备 ID
     */
    @TableId(value = "equipment_id", type = IdType.AUTO)
    private Integer equipmentId;

    /**
     * 设备编码
     */
    private String equipmentCode;

    /**
     * 设备名称
     */
    private String equipmentName;

    /**
     * 型号
     */
    private String model;

    /**
     * 制造商
     */
    private String manufacturer;

    /**
     * 购买日期
     */
    private LocalDate purchaseDate;

    /**
     * 存放位置
     */
    private String location;

    /**
     * 状态：1-正常 2-维修中 3-报废
     */
    private Byte status;

    private LocalDateTime createdAt;
}
