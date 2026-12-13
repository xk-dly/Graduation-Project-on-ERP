package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.service.WorkOrderCostService;
import com.sistaaa.erp.finance.vo.WorkOrderCostVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/work-order-costs")
public class WorkOrderCostController {

    private final WorkOrderCostService costService;

    public WorkOrderCostController(WorkOrderCostService costService) {
        this.costService = costService;
    }

    @GetMapping
    @RequiresPermission("finance:workOrderCost:list")
    public Result<PageResult<WorkOrderCostVO>> page(FinanceQueryDTO query) {
        return Result.success(costService.pageCosts(query));
    }

    @PostMapping("/generate/{workOrderId}")
    @RequiresPermission("finance:workOrderCost:generate")
    @OperationLog(module = "成本财务", action = "核算工单成本")
    public Result<WorkOrderCostVO> generate(@PathVariable Long workOrderId) {
        return Result.success(costService.generate(workOrderId));
    }

    @PostMapping("/generate-all")
    @RequiresPermission("finance:workOrderCost:generate")
    @OperationLog(module = "成本财务", action = "批量核算工单成本")
    public Result<Integer> generateAll() {
        return Result.success(costService.generateAll());
    }
}
