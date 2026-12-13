package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.TransactionDTO;
import com.sistaaa.erp.finance.service.TransactionService;
import com.sistaaa.erp.finance.vo.TransactionVO;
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
@RequestMapping("/api/finance/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    @RequiresPermission("finance:transaction:list")
    public Result<PageResult<TransactionVO>> page(FinanceQueryDTO query) {
        return Result.success(transactionService.pageTransactions(query));
    }

    @PostMapping
    @RequiresPermission("finance:transaction:add")
    @OperationLog(module = "成本财务", action = "新增经营收支")
    public Result<TransactionVO> create(@Valid @RequestBody TransactionDTO dto) {
        return Result.success(transactionService.createTransaction(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("finance:transaction:edit")
    @OperationLog(module = "成本财务", action = "编辑经营收支")
    public Result<TransactionVO> update(@PathVariable Long id, @Valid @RequestBody TransactionDTO dto) {
        return Result.success(transactionService.updateTransaction(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("finance:transaction:delete")
    @OperationLog(module = "成本财务", action = "删除经营收支")
    public Result<Void> delete(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return Result.success();
    }
}
