package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.system.dto.RoleDTO;
import com.sistaaa.erp.system.service.SysOperationLogService;
import com.sistaaa.erp.system.service.SysRoleService;
import com.sistaaa.erp.system.vo.LogVO;
import com.sistaaa.erp.system.vo.RoleVO;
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
@RequestMapping("/api/system/roles")
public class SysRoleController {

    private final SysRoleService roleService;
    private final SysOperationLogService logService;

    public SysRoleController(SysRoleService roleService, SysOperationLogService logService) {
        this.roleService = roleService;
        this.logService = logService;
    }

    @GetMapping
    @RequiresPermission("system:role:list")
    public Result<List<RoleVO>> list() {
        return Result.success(roleService.listRoles());
    }

    @GetMapping("/{id}")
    @RequiresPermission("system:role:list")
    public Result<RoleVO> get(@PathVariable Long id) {
        return Result.success(roleService.getRole(id));
    }

    @PostMapping
    @RequiresPermission("system:role:add")
    @OperationLog(module = "权限管理", action = "新增角色")
    public Result<RoleVO> create(@Valid @RequestBody RoleDTO dto) {
        return Result.success(roleService.createRole(dto, LoginUserContext.getOrThrow()));
    }

    @PutMapping("/{id}")
    @RequiresPermission("system:role:edit")
    @OperationLog(module = "权限管理", action = "编辑角色")
    public Result<RoleVO> update(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        return Result.success(roleService.updateRole(id, dto, LoginUserContext.getOrThrow()));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("system:role:delete")
    @OperationLog(module = "权限管理", action = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id, LoginUserContext.getOrThrow());
        return Result.success();
    }

    @GetMapping("/{id}/grant-history")
    @RequiresPermission("system:role:list")
    public Result<List<LogVO>> grantHistory(@PathVariable Long id) {
        return Result.success(logService.listAuthorizationHistory("/roles/" + id + "/permissions"));
    }

    @PutMapping("/{id}/permissions")
    @RequiresPermission("system:role:grant")
    @OperationLog(module = "权限管理", action = "角色授权")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        roleService.assignPermissions(id, permissionIds, LoginUserContext.getOrThrow());
        return Result.success();
    }
}
