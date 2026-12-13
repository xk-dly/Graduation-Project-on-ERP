package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.SalaryDTO;
import com.sistaaa.erp.hr.entity.Salary;
import com.sistaaa.erp.hr.vo.SalaryVO;

public interface SalaryService extends IService<Salary> {

    PageResult<SalaryVO> pageSalaries(HrQueryDTO query);

    SalaryVO createSalary(SalaryDTO dto);

    SalaryVO updateSalary(Long id, SalaryDTO dto);

    void deleteSalary(Long id);

    int generateMonth(String month);
}
