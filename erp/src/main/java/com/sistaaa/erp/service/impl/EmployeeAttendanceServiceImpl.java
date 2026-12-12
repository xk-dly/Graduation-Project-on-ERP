package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.EmployeeAttendance;
import com.sistaaa.erp.mapper.EmployeeAttendanceMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IEmployeeAttendanceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 员工打卡记录表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class EmployeeAttendanceServiceImpl extends ServiceImpl<EmployeeAttendanceMapper, EmployeeAttendance> implements IEmployeeAttendanceService {


    @Override
    public List<EmployeeAttendance> findAll() {
        return list();
    }

    @Override
    public boolean addEmployeeAttendance(EmployeeAttendance employeeAttendance) {
        return save(employeeAttendance);
    }

    @Override
    public boolean updateEmployeeAttendance(EmployeeAttendance employeeAttendance) {
        if (employeeAttendance.getAttendanceId() == null) {
            throw new ServiceException("打卡记录ID不能为空");
        }
        return updateById(employeeAttendance);
    }

    @Override
    public boolean deleteEmployeeAttendance(Integer id) {
        return removeById(id);
    }
}
