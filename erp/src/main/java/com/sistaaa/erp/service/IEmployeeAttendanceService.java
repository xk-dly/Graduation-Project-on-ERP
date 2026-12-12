package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.EmployeeAttendance;
import com.sistaaa.erp.entity.EmployeeAttendance;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 员工打卡记录表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IEmployeeAttendanceService extends IService<EmployeeAttendance> {

    List<EmployeeAttendance> findAll();

    boolean addEmployeeAttendance(EmployeeAttendance EmployeeAttendance);

    boolean updateEmployeeAttendance(EmployeeAttendance EmployeeAttendance);

    boolean deleteEmployeeAttendance(Integer id);

}
