package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Salary;
import com.sistaaa.erp.mapper.SalaryMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.ISalaryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 工资表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class SalaryServiceImpl extends ServiceImpl<SalaryMapper, Salary> implements ISalaryService {

    @Override
    public List<Salary> findAll() {
        return list();
    }

    @Override
    public boolean addSalary(Salary salary) {
        return save(salary);
    }

    @Override
    public boolean updateSalary(Salary salary) {
        if (salary.getSalaryId() == null) {
            throw new ServiceException("工资ID不能为空");
        }
        return updateById(salary);
    }

    @Override
    public boolean deleteSalary(Integer id) {
        return removeById(id);
    }
}
