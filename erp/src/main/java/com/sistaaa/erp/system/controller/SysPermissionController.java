package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.system.dto.PermissionBatchDTO;
import com.sistaaa.erp.system.dto.PermissionDTO;
import com.sistaaa.erp.system.dto.PermissionOrderDTO;
import com.sistaaa.erp.system.service.SysPermissionService;
import com.sistaaa.erp.system.vo.PermissionVO;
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

import java.util.List;

@RestController
@RequestMapping("/api/system/permissions")
public class SysPermissionController {

    private final SysPermissionService permissionService;

    public SysPermissionController(SysPermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @RequiresPermission("system:permission:list")
    public Result<List<PermissionVO>> tree() {
        return Result.success(permissionService.tree());
    }

    @PostMapping
    @RequiresPermission("system:permission:add")
    @OperationLog(module = "权限管理", action = "新增权限")
    public Result<PermissionVO> create(@Valid @RequestBody PermissionDTO dto) {
        return Result.success(permissionService.createPermission(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("system:permission:edit")
    @OperationLog(module = "权限管理", action = "编辑权限")
    public Result<PermissionVO> update(@PathVariable Long id, @Valid @RequestBody PermissionDTO dto) {
        return Result.success(permissionService.updatePermission(id, dto));
    }

    @PostMapping("/reorder")
    @RequiresPermission("system:permission:edit")
    @OperationLog(module = "权限管理", action = "权限排序调整")
    public Result<Void> reorder(@RequestBody List<PermissionOrderDTO> orders) {
        permissionService.reorder(orders);
        return Result.success();
    }

    @PostMapping("/batch-status")
    @RequiresPermission("system:permission:edit")
    @OperationLog(module = "权限管理", action = "批量启停权限")
    public Result<Void> batchStatus(@RequestBody PermissionBatchDTO dto) {
        permissionService.batchStatus(dto.getIds(), dto.getStatus());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("system:permission:delete")
    @OperationLog(module = "权限管理", action = "删除权限")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success();
    }
}
