package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Salary;
import com.sistaaa.erp.entity.Salary;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 工资表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface ISalaryService extends IService<Salary> {

    List<Salary> findAll();

    boolean addSalary(Salary Salary);

    boolean updateSalary(Salary Salary);

    boolean deleteSalary(Integer id);
}
