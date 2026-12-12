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
import java.time.LocalTime;

/**
 * <p>
 * 员工打卡记录表
 * </p>
 *
 * @author admin
 * @since 2026-05-04
 */
@Getter
@Setter
@ToString
@TableName("employee_attendance")
public class EmployeeAttendance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 打卡 ID
     */
    @TableId(value = "attendance_id", type = IdType.AUTO)
    private Integer attendanceId;

    /**
     * 员工 ID
     */
    private Integer employeeId;

    /**
     * 打卡时间
     */
    private LocalTime checkInTime;

    /**
     * 下班时间
     */
    private LocalTime checkOutTime;

    /**
     * 工作日期
     */
    private LocalDate workDate;

    /**
     * 状态：1-正常 2-迟到 3-早退 4-缺勤
     */
    private Byte status;

    /**
     * 打卡位置
     */
    private String location;

    private LocalDateTime createdAt;
}
