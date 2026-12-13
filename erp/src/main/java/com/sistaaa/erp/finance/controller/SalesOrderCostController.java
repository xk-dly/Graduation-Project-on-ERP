package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.SalesOrderCostDTO;
import com.sistaaa.erp.finance.service.SalesOrderCostService;
import com.sistaaa.erp.finance.vo.SalesOrderCostVO;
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
@RequestMapping("/api/finance/sales-order-costs")
public class SalesOrderCostController {

    private final SalesOrderCostService costService;

    public SalesOrderCostController(SalesOrderCostService costService) {
        this.costService = costService;
    }

    @GetMapping
    @RequiresPermission("finance:salesOrderCost:list")
    public Result<PageResult<SalesOrderCostVO>> page(FinanceQueryDTO query) {
        return Result.success(costService.pageCosts(query));
    }

    @PostMapping
    @RequiresPermission("finance:salesOrderCost:add")
    @OperationLog(module = "成本财务", action = "新增订单成本")
    public Result<SalesOrderCostVO> create(@Valid @RequestBody SalesOrderCostDTO dto) {
        return Result.success(costService.createCost(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("finance:salesOrderCost:edit")
    @OperationLog(module = "成本财务", action = "编辑订单成本")
    public Result<SalesOrderCostVO> update(@PathVariable Long id,
                                          @Valid @RequestBody SalesOrderCostDTO dto) {
        return Result.success(costService.updateCost(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("finance:salesOrderCost:delete")
    @OperationLog(module = "成本财务", action = "删除订单成本")
    public Result<Void> delete(@PathVariable Long id) {
        costService.deleteCost(id);
        return Result.success();
    }
}
