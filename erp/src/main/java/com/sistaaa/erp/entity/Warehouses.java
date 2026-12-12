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
 * 仓库表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
public class Warehouses implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库 ID
     */
    @TableId(value = "warehouse_id", type = IdType.AUTO)
    private Integer warehouseId;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库位置
     */
    private String location;

    /**
     * 仓库管理员 ID
     */
    private Integer managerId;

    /**
     * 容量
     */
    private Integer capacity;

    /**
     * 状态：1-启用 0-禁用
     */
    private Byte status;

    private LocalDateTime createdAt;
}
