package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 排班生成时只读引用的生产工单。
 */
@Data
@TableName("work_orders")
public class HrWorkOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long productId;
    private Long bomId;
    private BigDecimal quantity;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private Integer status;
    private Long deptId;
}
