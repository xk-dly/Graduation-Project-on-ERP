package com.sistaaa.erp.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("item_categories")
public class ItemCategory extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long parentId;
    private String categoryCode;
    private String categoryName;
    private Integer level;
    private Integer sortOrder;
    private Integer status;
    private String remark;
}
