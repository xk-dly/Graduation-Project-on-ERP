package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.ReceivableDTO;
import com.sistaaa.erp.finance.service.ReceivableService;
import com.sistaaa.erp.finance.vo.ReceivableAgingVO;
import com.sistaaa.erp.finance.vo.ReceivableVO;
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

@RestController
@RequestMapping("/api/finance/receivables")
public class ReceivableController {

    private final ReceivableService receivableService;

    public ReceivableController(ReceivableService receivableService) {
        this.receivableService = receivableService;
    }

    @GetMapping
    @RequiresPermission("finance:receivable:list")
    public Result<PageResult<ReceivableVO>> page(FinanceQueryDTO query) {
        return Result.success(receivableService.pageReceivables(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("finance:receivable:list")
    public Result<ReceivableVO> detail(@PathVariable Long id) {
        return Result.success(receivableService.getReceivable(id));
    }

    @GetMapping("/aging")
    @RequiresPermission("finance:receivable:list")
    public Result<ReceivableAgingVO> aging() {
        return Result.success(receivableService.aging());
    }

    @PostMapping
    @RequiresPermission("finance:receivable:add")
    @OperationLog(module = "成本财务", action = "新增应收账")
    public Result<ReceivableVO> create(@Valid @RequestBody ReceivableDTO dto) {
        return Result.success(receivableService.createReceivable(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("finance:receivable:edit")
    @OperationLog(module = "成本财务", action = "编辑应收账")
    public Result<ReceivableVO> update(@PathVariable Long id, @Valid @RequestBody ReceivableDTO dto) {
        return Result.success(receivableService.updateReceivable(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("finance:receivable:delete")
    @OperationLog(module = "成本财务", action = "删除应收账")
    public Result<Void> delete(@PathVariable Long id) {
        receivableService.deleteReceivable(id);
        return Result.success();
    }
}
