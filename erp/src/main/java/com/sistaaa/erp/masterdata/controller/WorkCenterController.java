package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WorkCenterDTO;
import com.sistaaa.erp.masterdata.service.WorkCenterService;
import com.sistaaa.erp.masterdata.vo.WorkCenterVO;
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

@RestController("masterdataWorkCenterController")
@RequestMapping("/api/masterdata/work-centers")
public class WorkCenterController {

    private final WorkCenterService workCenterService;

    public WorkCenterController(WorkCenterService workCenterService) {
        this.workCenterService = workCenterService;
    }

    @GetMapping
    @RequiresPermission("masterdata:workCenter:list")
    public Result<PageResult<WorkCenterVO>> page(PageQueryDTO query) {
        return Result.success(workCenterService.pageCenters(query));
    }

    @PostMapping
    @RequiresPermission("masterdata:workCenter:add")
    @OperationLog(module = "基础数据", action = "新增工作中心")
    public Result<WorkCenterVO> create(@Valid @RequestBody WorkCenterDTO dto) {
        return Result.success(workCenterService.createCenter(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:workCenter:edit")
    @OperationLog(module = "基础数据", action = "编辑工作中心")
    public Result<WorkCenterVO> update(@PathVariable Long id, @Valid @RequestBody WorkCenterDTO dto) {
        return Result.success(workCenterService.updateCenter(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:workCenter:delete")
    @OperationLog(module = "基础数据", action = "删除工作中心")
    public Result<Void> delete(@PathVariable Long id) {
        workCenterService.deleteCenter(id);
        return Result.success();
    }
}
