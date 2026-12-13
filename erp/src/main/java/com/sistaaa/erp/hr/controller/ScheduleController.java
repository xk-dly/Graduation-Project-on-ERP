package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ScheduleApplyDTO;
import com.sistaaa.erp.hr.dto.ScheduleGenerateDTO;
import com.sistaaa.erp.hr.dto.SchedulePlanDTO;
import com.sistaaa.erp.hr.service.ScheduleService;
import com.sistaaa.erp.hr.vo.SchedulePlanVO;
import com.sistaaa.erp.hr.vo.ScheduleSuggestionVO;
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

import java.util.List;

@RestController("hrScheduleController")
@RequestMapping("/api/hr/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/plans")
    @RequiresPermission("hr:schedule:list")
    public Result<PageResult<SchedulePlanVO>> page(HrQueryDTO query) {
        return Result.success(scheduleService.pagePlans(query));
    }

    @GetMapping("/plans/{id}")
    @RequiresPermission("hr:schedule:list")
    public Result<SchedulePlanVO> get(@PathVariable Long id) {
        return Result.success(scheduleService.getPlan(id));
    }

    @PostMapping("/plans")
    @RequiresPermission("hr:schedule:add")
    @OperationLog(module = "员工与排班", action = "新增排班计划")
    public Result<SchedulePlanVO> create(@Valid @RequestBody SchedulePlanDTO dto) {
        return Result.success(scheduleService.createPlan(dto));
    }

    @PutMapping("/plans/{id}")
    @RequiresPermission("hr:schedule:edit")
    @OperationLog(module = "员工与排班", action = "编辑排班计划")
    public Result<SchedulePlanVO> update(@PathVariable Long id, @Valid @RequestBody SchedulePlanDTO dto) {
        return Result.success(scheduleService.updatePlan(id, dto));
    }

    @DeleteMapping("/plans/{id}")
    @RequiresPermission("hr:schedule:delete")
    @OperationLog(module = "员工与排班", action = "删除排班计划")
    public Result<Void> delete(@PathVariable Long id) {
        scheduleService.deletePlan(id);
        return Result.success();
    }

    @PostMapping("/generate")
    @RequiresPermission("hr:schedule:generate")
    public Result<List<ScheduleSuggestionVO>> generate(@RequestBody ScheduleGenerateDTO dto) {
        return Result.success(scheduleService.generateSuggestions(dto));
    }

    @PostMapping("/apply")
    @RequiresPermission("hr:schedule:generate")
    @OperationLog(module = "员工与排班", action = "应用智能排班建议")
    public Result<SchedulePlanVO> apply(@Valid @RequestBody ScheduleApplyDTO dto) {
        return Result.success(scheduleService.applySuggestions(dto));
    }
}
