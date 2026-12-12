package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Employees;
import com.sistaaa.erp.service.IEmployeesService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 员工表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeesController {

    @Autowired
    IEmployeesService iEmployeesService;

    @GetMapping("/get")
    public Result<List<Employees>>  getAllEmployees() {
        return Result.success(iEmployeesService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addEmployee(@RequestBody Employees employees) {
        iEmployeesService.addEmployees(employees);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateEmployee(@RequestBody Employees employees) {
        iEmployeesService.updateEmployees(employees);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteEmployee(@PathVariable Integer id) {
        iEmployeesService.deleteEmployees(id);
        return Result.success();
    }
}
