package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("schedule_plans")
public class SchedulePlan extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String planCode;
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long deptId;
    private Integer status;
    private String remark;
}
