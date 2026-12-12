package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Employees;
import com.sistaaa.erp.mapper.EmployeesMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IEmployeesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 员工表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class EmployeesServiceImpl extends ServiceImpl<EmployeesMapper, Employees> implements IEmployeesService {

    @Override
    public List<Employees> findAll() {
        return list();
    }

    @Override
    public boolean addEmployees(Employees employees) {
        return save(employees);
    }

    @Override
    public boolean updateEmployees(Employees employees) {
        if (employees.getEmployeeId() == null) {
            throw new ServiceException("员工ID不能为空");
        }
        return updateById(employees);
    }

    @Override
    public boolean deleteEmployees(Integer id) {
        return removeById(id);
    }
}
