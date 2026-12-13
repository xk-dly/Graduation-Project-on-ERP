package com.sistaaa.erp.production.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.CompletionDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.service.WorkOrderCompletionService;
import com.sistaaa.erp.production.vo.CompletionVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production/completions")
public class WorkOrderCompletionController {

    private final WorkOrderCompletionService completionService;

    public WorkOrderCompletionController(WorkOrderCompletionService completionService) {
        this.completionService = completionService;
    }

    @GetMapping
    @RequiresPermission("production:completion:list")
    public Result<PageResult<CompletionVO>> page(ProductionQueryDTO query) {
        return Result.success(completionService.pageCompletions(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("production:completion:list")
    public Result<CompletionVO> detail(@PathVariable Long id) {
        return Result.success(completionService.getCompletion(id));
    }

    @PostMapping
    @RequiresPermission("production:completion:add")
    @OperationLog(module = "生产管理", action = "完工入库")
    public Result<CompletionVO> create(@Valid @RequestBody CompletionDTO dto) {
        return Result.success(completionService.createCompletion(dto));
    }
}
