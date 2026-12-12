package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.EmployeeAttendance;
import com.sistaaa.erp.service.IEmployeeAttendanceService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 员工打卡记录表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/employeeAttendance")
public class EmployeeAttendanceController {

    @Autowired
    IEmployeeAttendanceService iEmployeeAttendanceService;

    @GetMapping("/get")
    public Result<List<EmployeeAttendance>> getAllEmployeeAttendance() {
        return Result.success(iEmployeeAttendanceService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addEmployeeAttendance(@RequestBody EmployeeAttendance employeeAttendance) {
        iEmployeeAttendanceService.addEmployeeAttendance(employeeAttendance);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateEmployeeAttendance(@RequestBody EmployeeAttendance employeeAttendance) {
        iEmployeeAttendanceService.updateEmployeeAttendance(employeeAttendance);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteEmployeeAttendance(@PathVariable Integer id) {
        iEmployeeAttendanceService.deleteEmployeeAttendance(id);
        return Result.success();
    }
}
