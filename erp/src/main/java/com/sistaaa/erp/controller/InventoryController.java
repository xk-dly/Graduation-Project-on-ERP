package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Inventory;
import com.sistaaa.erp.service.IInventoryService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 实时库存表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    IInventoryService inventoryService;

    @GetMapping("/get")
    public Result<List<Inventory>>  getInventory() {
        return Result.success(inventoryService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addInventory(@RequestBody Inventory inventory) {
        inventoryService.addInventory(inventory);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateInventory(@RequestBody Inventory inventory) {
        inventoryService.updateInventory(inventory);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteInventory(@PathVariable Integer id) {
        inventoryService.deleteInventory(id);
        return Result.success();
    }
}
