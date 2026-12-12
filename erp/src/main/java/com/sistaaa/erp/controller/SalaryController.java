package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Salary;
import com.sistaaa.erp.service.ISalaryService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 工资表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    @Autowired
    ISalaryService salaryService;

    @GetMapping("/get")
    public Result<List<Salary>> getAllSalary() {
        return Result.success(salaryService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addSalary(@RequestBody Salary salary) {
        salaryService.addSalary(salary);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateSalary(@RequestBody Salary salary) {
        salaryService.updateSalary(salary);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSalary(@PathVariable Integer id) {
        salaryService.deleteSalary(id);
        return Result.success();
    }
}
