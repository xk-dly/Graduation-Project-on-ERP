package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.EmployeeDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.vo.EmployeeVO;

public interface EmployeeService extends IService<Employee> {

    PageResult<EmployeeVO> pageEmployees(HrQueryDTO query);

    EmployeeVO createEmployee(EmployeeDTO dto);

    EmployeeVO updateEmployee(Long id, EmployeeDTO dto);

    void deleteEmployee(Long id);
}
