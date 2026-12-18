package com.sistaaa.erp.inventory.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.dto.OutboundCompleteDTO;
import com.sistaaa.erp.inventory.dto.OutboundDTO;
import com.sistaaa.erp.inventory.service.OutboundService;
import com.sistaaa.erp.inventory.vo.OutboundOrderVO;
import com.sistaaa.erp.inventory.vo.OutboundShortageVO;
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
@RequestMapping("/api/inventory/outbounds")
public class OutboundController {

    private final OutboundService outboundService;

    public OutboundController(OutboundService outboundService) {
        this.outboundService = outboundService;
    }

    @GetMapping
    @RequiresPermission("inventory:outbound:list")
    public Result<PageResult<OutboundOrderVO>> page(InventoryQueryDTO query) {
        return Result.success(outboundService.pageOutbounds(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("inventory:outbound:list")
    public Result<OutboundOrderVO> detail(@PathVariable Long id) {
        return Result.success(outboundService.getOutbound(id));
    }

    @PostMapping
    @RequiresPermission("inventory:outbound:add")
    @OperationLog(module = "库存管理", action = "新增出库单")
    public Result<OutboundOrderVO> create(@Valid @RequestBody OutboundDTO dto) {
        return Result.success(outboundService.createOutbound(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("inventory:outbound:edit")
    @OperationLog(module = "库存管理", action = "编辑出库单")
    public Result<OutboundOrderVO> update(@PathVariable Long id, @Valid @RequestBody OutboundDTO dto) {
        return Result.success(outboundService.updateOutbound(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("inventory:outbound:delete")
    @OperationLog(module = "库存管理", action = "删除出库单")
    public Result<Void> delete(@PathVariable Long id) {
        outboundService.deleteOutbound(id);
        return Result.success();
    }

    @GetMapping("/shortage")
    @RequiresPermission("inventory:outbound:list")
    public Result<java.util.List<OutboundShortageVO>> shortage(
            @org.springframework.web.bind.annotation.RequestParam(required = false) Long warehouseId) {
        return Result.success(outboundService.shortageForecast(warehouseId));
    }

    @PostMapping("/{id}/complete")
    @RequiresPermission("inventory:outbound:complete")
    @OperationLog(module = "库存管理", action = "完成出库")
    public Result<OutboundOrderVO> complete(@PathVariable Long id,
                                            @Valid @RequestBody OutboundCompleteDTO dto) {
        return Result.success(outboundService.completeOutbound(id, dto));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("inventory:outbound:complete")
    @OperationLog(module = "库存管理", action = "取消出库")
    public Result<OutboundOrderVO> cancel(@PathVariable Long id) {
        return Result.success(outboundService.cancelOutbound(id));
    }
}
