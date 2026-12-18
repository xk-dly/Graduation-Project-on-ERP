package com.sistaaa.erp.production.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.vo.OutboundOrderVO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.WorkOrderDTO;
import com.sistaaa.erp.production.service.WorkOrderService;
import com.sistaaa.erp.production.vo.WorkOrderVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping
    @RequiresPermission("production:workOrder:list")
    public Result<PageResult<WorkOrderVO>> page(ProductionQueryDTO query) {
        return Result.success(workOrderService.pageWorkOrders(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("production:workOrder:list")
    public Result<WorkOrderVO> detail(@PathVariable Long id) {
        return Result.success(workOrderService.getWorkOrder(id));
    }

    @GetMapping("/sales-shortage")
    @RequiresPermission("production:workOrder:list")
    public Result<java.util.List<com.sistaaa.erp.production.vo.SalesShortageVO>> salesShortage() {
        return Result.success(workOrderService.salesShortage());
    }

    @PostMapping
    @RequiresPermission("production:workOrder:add")
    @OperationLog(module = "生产管理", action = "新增生产工单")
    public Result<WorkOrderVO> create(@Valid @RequestBody WorkOrderDTO dto) {
        return Result.success(workOrderService.createWorkOrder(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("production:workOrder:edit")
    @OperationLog(module = "生产管理", action = "编辑生产工单")
    public Result<WorkOrderVO> update(@PathVariable Long id, @Valid @RequestBody WorkOrderDTO dto) {
        return Result.success(workOrderService.updateWorkOrder(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("production:workOrder:delete")
    @OperationLog(module = "生产管理", action = "删除生产工单")
    public Result<Void> delete(@PathVariable Long id) {
        workOrderService.deleteWorkOrder(id);
        return Result.success();
    }

    @PostMapping("/{id}/release")
    @RequiresPermission("production:workOrder:release")
    @OperationLog(module = "生产管理", action = "下达生产工单")
    public Result<WorkOrderVO> release(@PathVariable Long id) {
        return Result.success(workOrderService.releaseWorkOrder(id));
    }

    @PostMapping("/{id}/start")
    @RequiresPermission("production:workOrder:release")
    @OperationLog(module = "生产管理", action = "开始生产")
    public Result<WorkOrderVO> start(@PathVariable Long id) {
        return Result.success(workOrderService.startWorkOrder(id));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("production:workOrder:release")
    @OperationLog(module = "生产管理", action = "取消生产工单")
    public Result<WorkOrderVO> cancel(@PathVariable Long id) {
        return Result.success(workOrderService.cancelWorkOrder(id));
    }

    @PostMapping("/{id}/issue")
    @RequiresPermission("production:workOrder:issue")
    @OperationLog(module = "生产管理", action = "工单领料")
    public Result<OutboundOrderVO> issue(@PathVariable Long id,
                                         @RequestParam Long warehouseId) {
        return Result.success(workOrderService.issueMaterials(id, warehouseId));
    }
}
