package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Employees;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 员工表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IEmployeesService extends IService<Employees> {

    List<Employees> findAll();

    boolean addEmployees(Employees Employees);

    boolean updateEmployees(Employees Employees);

    boolean deleteEmployees(Integer id);
}
