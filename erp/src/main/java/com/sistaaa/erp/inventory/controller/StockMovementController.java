package com.sistaaa.erp.inventory.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.service.StockMovementService;
import com.sistaaa.erp.inventory.vo.StockMovementVO;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/movements")
public class StockMovementController {

    private final StockMovementService movementService;

    public StockMovementController(StockMovementService movementService) {
        this.movementService = movementService;
    }

    @GetMapping
    @RequiresPermission("inventory:movement:list")
    public Result<PageResult<StockMovementVO>> page(InventoryQueryDTO query) {
        return Result.success(movementService.pageMovements(query));
    }
}
