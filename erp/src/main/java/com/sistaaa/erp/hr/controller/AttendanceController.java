package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.AttendanceDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.service.AttendanceService;
import com.sistaaa.erp.hr.vo.AttendanceVO;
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

@RestController("hrAttendanceController")
@RequestMapping("/api/hr/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    @RequiresPermission("hr:attendance:list")
    public Result<PageResult<AttendanceVO>> page(HrQueryDTO query) {
        return Result.success(attendanceService.pageAttendance(query));
    }

    @PostMapping
    @RequiresPermission("hr:attendance:add")
    @OperationLog(module = "员工与排班", action = "新增考勤")
    public Result<AttendanceVO> create(@Valid @RequestBody AttendanceDTO dto) {
        return Result.success(attendanceService.createAttendance(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:attendance:edit")
    @OperationLog(module = "员工与排班", action = "编辑考勤")
    public Result<AttendanceVO> update(@PathVariable Long id, @Valid @RequestBody AttendanceDTO dto) {
        return Result.success(attendanceService.updateAttendance(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:attendance:delete")
    @OperationLog(module = "员工与排班", action = "删除考勤")
    public Result<Void> delete(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return Result.success();
    }
}
