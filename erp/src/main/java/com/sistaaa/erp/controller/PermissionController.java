package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Permission;
import com.sistaaa.erp.service.IPermissionService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 权限表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    @Autowired
    IPermissionService permissionService;

    @GetMapping("/get")
    public Result<List<Permission>> getAllPermission() {
        return Result.success(permissionService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addPermission(@RequestBody Permission permission) {
        permissionService.addPermission(permission);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updatePermission(@RequestBody Permission permission) {
        permissionService.updatePermission(permission);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePermission(@PathVariable Integer id) {
        permissionService.deletePermission(id);
        return Result.success();
    }
}
