package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ShiftDTO;
import com.sistaaa.erp.hr.service.ShiftService;
import com.sistaaa.erp.hr.vo.ShiftVO;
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
import org.springframework.web.bind.annotation.RestController;

@RestController("hrShiftController")
@RequestMapping("/api/hr/shifts")
public class ShiftController {

    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @GetMapping
    @RequiresPermission("hr:shift:list")
    public Result<PageResult<ShiftVO>> page(HrQueryDTO query) {
        return Result.success(shiftService.pageShifts(query));
    }

    @PostMapping
    @RequiresPermission("hr:shift:add")
    @OperationLog(module = "员工与排班", action = "新增班次")
    public Result<ShiftVO> create(@Valid @RequestBody ShiftDTO dto) {
        return Result.success(shiftService.createShift(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:shift:edit")
    @OperationLog(module = "员工与排班", action = "编辑班次")
    public Result<ShiftVO> update(@PathVariable Long id, @Valid @RequestBody ShiftDTO dto) {
        return Result.success(shiftService.updateShift(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:shift:delete")
    @OperationLog(module = "员工与排班", action = "删除班次")
    public Result<Void> delete(@PathVariable Long id) {
        shiftService.deleteShift(id);
        return Result.success();
    }
}
