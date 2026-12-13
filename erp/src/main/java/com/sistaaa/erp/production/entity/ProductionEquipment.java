package com.sistaaa.erp.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("production_equipment")
public class ProductionEquipment extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String equipmentCode;
    private String equipmentName;
    private String model;
    private String manufacturer;
    private LocalDate purchaseDate;
    private String location;
    private Long workCenterId;
    private Integer status;
    private String remark;
}
