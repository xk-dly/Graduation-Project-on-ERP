package com.sistaaa.erp.inventory.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InboundDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.service.InboundService;
import com.sistaaa.erp.inventory.vo.InboundOrderVO;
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
@RequestMapping("/api/inventory/inbounds")
public class InboundController {

    private final InboundService inboundService;

    public InboundController(InboundService inboundService) {
        this.inboundService = inboundService;
    }

    @GetMapping
    @RequiresPermission("inventory:inbound:list")
    public Result<PageResult<InboundOrderVO>> page(InventoryQueryDTO query) {
        return Result.success(inboundService.pageInbounds(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("inventory:inbound:list")
    public Result<InboundOrderVO> detail(@PathVariable Long id) {
        return Result.success(inboundService.getInbound(id));
    }

    @PostMapping
    @RequiresPermission("inventory:inbound:add")
    @OperationLog(module = "库存管理", action = "新增入库单")
    public Result<InboundOrderVO> create(@Valid @RequestBody InboundDTO dto) {
        return Result.success(inboundService.createInbound(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("inventory:inbound:edit")
    @OperationLog(module = "库存管理", action = "编辑入库单")
    public Result<InboundOrderVO> update(@PathVariable Long id, @Valid @RequestBody InboundDTO dto) {
        return Result.success(inboundService.updateInbound(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("inventory:inbound:delete")
    @OperationLog(module = "库存管理", action = "删除入库单")
    public Result<Void> delete(@PathVariable Long id) {
        inboundService.deleteInbound(id);
        return Result.success();
    }

    @PostMapping("/{id}/complete")
    @RequiresPermission("inventory:inbound:complete")
    @OperationLog(module = "库存管理", action = "完成入库")
    public Result<InboundOrderVO> complete(@PathVariable Long id) {
        return Result.success(inboundService.completeInbound(id));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("inventory:inbound:complete")
    @OperationLog(module = "库存管理", action = "取消入库")
    public Result<InboundOrderVO> cancel(@PathVariable Long id) {
        return Result.success(inboundService.cancelInbound(id));
    }

    @PostMapping("/from-receipt/{receiptId}")
    @RequiresPermission("inventory:inbound:add")
    @OperationLog(module = "库存管理", action = "到货验收生成入库单")
    public Result<InboundOrderVO> fromReceipt(@PathVariable Long receiptId) {
        return Result.success(inboundService.createFromReceipt(receiptId));
    }
}
