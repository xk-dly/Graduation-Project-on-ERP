package com.sistaaa.erp.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("warehouse_locations")
public class WarehouseLocation extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long warehouseId;
    private String locationCode;
    private String locationName;
    private String zone;
    private Integer status;
    private String remark;
}
