package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shifts")
public class Shift extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String shiftCode;
    private String shiftName;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer restMinutes;
    private Integer isCrossDay;
    private Integer status;
    private String remark;
}
