package com.sistaaa.erp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * BOM 表（父件与子件的关系）
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
public class Bom implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * BOM ID
     */
    @TableId(value = "bom_id", type = IdType.AUTO)
    private Integer bomId;

    /**
     * 父件物料 ID
     */
    private Integer parentItemId;

    /**
     * 子件物料 ID
     */
    private Integer childItemId;

    /**
     * 材料用量
     */
    private BigDecimal quantity;

    /**
     * 产出量
     */
    private BigDecimal output;

    /**
     * 工艺
     */
    private Integer peId;

    /**
     * 损耗率%
     */
    private BigDecimal efficiency;

    /**
     * 版本号
     */
    private String version;

    /**
     * 是否启用
     */
    private Byte isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updated_at;
}
