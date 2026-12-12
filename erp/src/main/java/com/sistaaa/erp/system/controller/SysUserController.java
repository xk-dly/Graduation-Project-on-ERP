package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.system.dto.AuditUserDTO;
import com.sistaaa.erp.system.dto.GrantRoleDTO;
import com.sistaaa.erp.system.dto.ResetPasswordDTO;
import com.sistaaa.erp.system.dto.StatusDTO;
import com.sistaaa.erp.system.dto.UserCreateDTO;
import com.sistaaa.erp.system.dto.UserPermissionDTO;
import com.sistaaa.erp.system.dto.UserQueryDTO;
import com.sistaaa.erp.system.dto.UserUpdateDTO;
import com.sistaaa.erp.system.service.SysUserService;
import com.sistaaa.erp.system.vo.PermissionDiffVO;
import com.sistaaa.erp.system.vo.RoleVO;
import com.sistaaa.erp.system.vo.UserVO;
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
@RequestMapping("/api/system/users")
public class SysUserController {

    private final SysUserService userService;

    public SysUserController(SysUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @RequiresPermission("system:user:list")
    public Result<PageResult<UserVO>> page(UserQueryDTO query) {
        return Result.success(userService.pageUsers(query, LoginUserContext.getOrThrow()));
    }

    @GetMapping("/{id}")
    @RequiresPermission("system:user:list")
    public Result<UserVO> get(@PathVariable Long id) {
        return Result.success(userService.getUser(id));
    }

    @PostMapping
    @RequiresPermission("system:user:add")
    @OperationLog(module = "用户管理", action = "新增用户")
    public Result<UserVO> create(@Valid @RequestBody UserCreateDTO dto) {
        return Result.success(userService.createUser(dto, LoginUserContext.getOrThrow()));
    }

    @PutMapping("/{id}")
    @RequiresPermission("system:user:edit")
    @OperationLog(module = "用户管理", action = "编辑用户")
    public Result<UserVO> update(@PathVariable Long id, @RequestBody UserUpdateDTO dto) {
        return Result.success(userService.updateUser(id, dto, LoginUserContext.getOrThrow()));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("system:user:delete")
    @OperationLog(module = "用户管理", action = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id, LoginUserContext.getOrThrow());
        return Result.success();
    }

    @PostMapping("/{id}/status")
    @RequiresPermission("system:user:edit")
    @OperationLog(module = "用户管理", action = "修改用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        userService.updateStatus(id, dto.getStatus(), LoginUserContext.getOrThrow());
        return Result.success();
    }

    @PostMapping("/{id}/audit")
    @RequiresPermission("system:user:audit")
    @OperationLog(module = "用户管理", action = "审核用户")
    public Result<Void> audit(@PathVariable Long id, @RequestBody AuditUserDTO dto) {
        userService.auditUser(id, dto, LoginUserContext.getOrThrow());
        return Result.success();
    }

    @PostMapping("/{id}/reset-password")
    @RequiresPermission("system:user:resetPwd")
    @OperationLog(module = "用户管理", action = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {
        userService.resetPassword(id, dto.getNewPassword(), LoginUserContext.getOrThrow());
        return Result.success();
    }

    @PostMapping("/{id}/grant-roles/preview")
    @RequiresPermission("system:user:edit")
    public Result<PermissionDiffVO> previewGrantRoles(@PathVariable Long id,
                                                      @Valid @RequestBody GrantRoleDTO dto) {
        return Result.success(userService.previewGrantRoles(id, dto.getRoleIds(),
                LoginUserContext.getOrThrow()));
    }

    @PostMapping("/{id}/grant-roles")
    @RequiresPermission("system:user:edit")
    @OperationLog(module = "权限管理", action = "分配角色")
    public Result<PermissionDiffVO> grantRoles(@PathVariable Long id,
                                               @Valid @RequestBody GrantRoleDTO dto) {
        return Result.success(userService.grantRoles(id, dto.getRoleIds(),
                LoginUserContext.getOrThrow()));
    }

    @PutMapping("/{id}/permissions")
    @RequiresPermission("system:user:edit")
    @OperationLog(module = "权限管理", action = "用户权限微调")
    public Result<Void> savePermissions(@PathVariable Long id,
                                        @RequestBody List<UserPermissionDTO> permissions) {
        userService.saveUserPermissions(id, permissions, LoginUserContext.getOrThrow());
        return Result.success();
    }

    @GetMapping("/{id}/roles")
    @RequiresPermission("system:user:list")
    public Result<List<RoleVO>> roles(@PathVariable Long id) {
        return Result.success(userService.getUserRoles(id));
    }
}
