package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.system.dto.DeptDTO;
import com.sistaaa.erp.system.service.SysDeptService;
import com.sistaaa.erp.system.vo.DeptVO;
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
@RequestMapping("/api/system/depts")
public class SysDeptController {

    private final SysDeptService deptService;

    public SysDeptController(SysDeptService deptService) {
        this.deptService = deptService;
    }

    @GetMapping
    @RequiresPermission("system:dept:list")
    public Result<List<DeptVO>> tree() {
        return Result.success(deptService.tree());
    }

    @PostMapping
    @RequiresPermission("system:dept:add")
    @OperationLog(module = "系统管理", action = "新增部门")
    public Result<DeptVO> create(@Valid @RequestBody DeptDTO dto) {
        return Result.success(deptService.createDept(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("system:dept:edit")
    @OperationLog(module = "系统管理", action = "编辑部门")
    public Result<DeptVO> update(@PathVariable Long id, @Valid @RequestBody DeptDTO dto) {
        return Result.success(deptService.updateDept(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("system:dept:delete")
    @OperationLog(module = "系统管理", action = "删除部门")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.success();
    }
}
