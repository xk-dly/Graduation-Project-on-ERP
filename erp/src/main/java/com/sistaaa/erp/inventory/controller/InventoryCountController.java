package com.sistaaa.erp.inventory.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.CountDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.service.InventoryCountService;
import com.sistaaa.erp.inventory.vo.InventoryCountVO;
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
@RequestMapping("/api/inventory/counts")
public class InventoryCountController {

    private final InventoryCountService countService;

    public InventoryCountController(InventoryCountService countService) {
        this.countService = countService;
    }

    @GetMapping
    @RequiresPermission("inventory:count:list")
    public Result<PageResult<InventoryCountVO>> page(InventoryQueryDTO query) {
        return Result.success(countService.pageCounts(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("inventory:count:list")
    public Result<InventoryCountVO> detail(@PathVariable Long id) {
        return Result.success(countService.getCount(id));
    }

    @PostMapping
    @RequiresPermission("inventory:count:add")
    @OperationLog(module = "库存管理", action = "新增盘点单")
    public Result<InventoryCountVO> create(@Valid @RequestBody CountDTO dto) {
        return Result.success(countService.createCount(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("inventory:count:edit")
    @OperationLog(module = "库存管理", action = "编辑盘点单")
    public Result<InventoryCountVO> update(@PathVariable Long id, @Valid @RequestBody CountDTO dto) {
        return Result.success(countService.updateCount(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("inventory:count:delete")
    @OperationLog(module = "库存管理", action = "删除盘点单")
    public Result<Void> delete(@PathVariable Long id) {
        countService.deleteCount(id);
        return Result.success();
    }

    @PostMapping("/{id}/start")
    @RequiresPermission("inventory:count:edit")
    @OperationLog(module = "库存管理", action = "开始盘点")
    public Result<InventoryCountVO> start(@PathVariable Long id) {
        return Result.success(countService.startCount(id));
    }

    @PostMapping("/{id}/complete")
    @RequiresPermission("inventory:count:complete")
    @OperationLog(module = "库存管理", action = "完成盘点")
    public Result<InventoryCountVO> complete(@PathVariable Long id) {
        return Result.success(countService.completeCount(id));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("inventory:count:complete")
    @OperationLog(module = "库存管理", action = "取消盘点")
    public Result<InventoryCountVO> cancel(@PathVariable Long id) {
        return Result.success(countService.cancelCount(id));
    }
}
