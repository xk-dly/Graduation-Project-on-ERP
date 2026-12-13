package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessDTO;
import com.sistaaa.erp.masterdata.service.ProcessService;
import com.sistaaa.erp.masterdata.vo.ProcessVO;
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

@RestController("masterdataProcessController")
@RequestMapping("/api/masterdata/processes")
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @GetMapping
    @RequiresPermission("masterdata:process:list")
    public Result<PageResult<ProcessVO>> page(PageQueryDTO query) {
        return Result.success(processService.pageProcesses(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("masterdata:process:list")
    public Result<ProcessVO> get(@PathVariable Long id) {
        return Result.success(processService.getProcess(id));
    }

    @PostMapping
    @RequiresPermission("masterdata:process:add")
    @OperationLog(module = "基础数据", action = "新增工序")
    public Result<ProcessVO> create(@Valid @RequestBody ProcessDTO dto) {
        return Result.success(processService.createProcess(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:process:edit")
    @OperationLog(module = "基础数据", action = "编辑工序")
    public Result<ProcessVO> update(@PathVariable Long id, @Valid @RequestBody ProcessDTO dto) {
        return Result.success(processService.updateProcess(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:process:delete")
    @OperationLog(module = "基础数据", action = "删除工序")
    public Result<Void> delete(@PathVariable Long id) {
        processService.deleteProcess(id);
        return Result.success();
    }
}
