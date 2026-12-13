package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.service.InventoryCostService;
import com.sistaaa.erp.finance.vo.InventoryCostVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/inventory-costs")
public class InventoryCostController {

    private final InventoryCostService costService;

    public InventoryCostController(InventoryCostService costService) {
        this.costService = costService;
    }

    @GetMapping
    @RequiresPermission("finance:inventoryCost:list")
    public Result<PageResult<InventoryCostVO>> page(FinanceQueryDTO query) {
        return Result.success(costService.pageCosts(query));
    }

    @PostMapping("/generate")
    @RequiresPermission("finance:inventoryCost:generate")
    @OperationLog(module = "成本财务", action = "重新核算库存价值")
    public Result<Integer> generate() {
        return Result.success(costService.generate());
    }
}
