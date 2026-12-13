package com.sistaaa.erp.inventory.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.service.InventoryService;
import com.sistaaa.erp.inventory.vo.InventoryVO;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("inventoryStockController")
@RequestMapping("/api/inventory/stock")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    @RequiresPermission("inventory:stock:list")
    public Result<PageResult<InventoryVO>> page(InventoryQueryDTO query) {
        return Result.success(inventoryService.pageInventory(query));
    }

    @GetMapping("/list")
    @RequiresPermission("inventory:stock:list")
    public Result<List<InventoryVO>> list(@RequestParam(required = false) Long warehouseId,
                                          @RequestParam(required = false) Long itemId) {
        return Result.success(inventoryService.listStock(warehouseId, itemId));
    }
}
