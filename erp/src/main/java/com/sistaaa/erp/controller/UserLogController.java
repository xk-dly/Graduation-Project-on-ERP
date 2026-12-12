package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.UserLog;
import com.sistaaa.erp.service.IUserLogService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户日志表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/userLog")
public class UserLogController {

    @Autowired
    IUserLogService userLogService;

    @GetMapping("/get")
    public Result<List<UserLog>> getAllUserLogs() {
        return Result.success(userLogService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addUserLog(@RequestBody UserLog userLog) {
        userLogService.addUserLog(userLog);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateUserLog(@RequestBody UserLog userLog) {
        userLogService.updateUserLog(userLog);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUserLog(@PathVariable Integer id) {
        userLogService.deleteUserLog(id);
        return Result.success();
    }
}
