package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.EmployeeDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.hr.vo.EmployeeVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("hrEmployeeController")
@RequestMapping("/api/hr/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @RequiresPermission("hr:employee:list")
    public Result<PageResult<EmployeeVO>> page(HrQueryDTO query) {
        return Result.success(employeeService.pageEmployees(query));
    }

    @PostMapping
    @RequiresPermission("hr:employee:add")
    @OperationLog(module = "员工与排班", action = "新增员工")
    public Result<EmployeeVO> create(@Valid @RequestBody EmployeeDTO dto) {
        return Result.success(employeeService.createEmployee(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:employee:edit")
    @OperationLog(module = "员工与排班", action = "编辑员工")
    public Result<EmployeeVO> update(@PathVariable Long id, @Valid @RequestBody EmployeeDTO dto) {
        return Result.success(employeeService.updateEmployee(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:employee:delete")
    @OperationLog(module = "员工与排班", action = "删除员工")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.success();
    }
}
