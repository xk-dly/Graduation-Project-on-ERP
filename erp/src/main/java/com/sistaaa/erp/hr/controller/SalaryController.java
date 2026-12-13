package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.SalaryDTO;
import com.sistaaa.erp.hr.service.SalaryService;
import com.sistaaa.erp.hr.vo.SalaryVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController("hrSalaryController")
@RequestMapping("/api/hr/salaries")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @GetMapping
    @RequiresPermission("hr:salary:list")
    public Result<PageResult<SalaryVO>> page(HrQueryDTO query) {
        return Result.success(salaryService.pageSalaries(query));
    }

    @PostMapping("/generate")
    @RequiresPermission("hr:salary:add")
    @OperationLog(module = "员工与排班", action = "按月生成工资")
    public Result<Integer> generate(@RequestParam String month) {
        return Result.success(salaryService.generateMonth(month));
    }

    @PostMapping
    @RequiresPermission("hr:salary:add")
    @OperationLog(module = "员工与排班", action = "新增工资")
    public Result<SalaryVO> create(@Valid @RequestBody SalaryDTO dto) {
        return Result.success(salaryService.createSalary(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:salary:edit")
    @OperationLog(module = "员工与排班", action = "编辑工资")
    public Result<SalaryVO> update(@PathVariable Long id, @Valid @RequestBody SalaryDTO dto) {
        return Result.success(salaryService.updateSalary(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:salary:delete")
    @OperationLog(module = "员工与排班", action = "删除工资")
    public Result<Void> delete(@PathVariable Long id) {
        salaryService.deleteSalary(id);
        return Result.success();
    }
}
