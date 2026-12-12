package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Warehouses;
import com.sistaaa.erp.service.IWarehousesService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 仓库表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/warehouses")
public class WarehousesController {

    @Autowired
    IWarehousesService warehousesService;

    @GetMapping("/get")
    public Result<List<Warehouses>> getAllWarehouses() {
        return Result.success(warehousesService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addWarehouses(@RequestBody Warehouses warehouses) {
        warehousesService.addWarehouses(warehouses);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateWarehouses(@RequestBody Warehouses warehouses) {
        warehousesService.updateWarehouses(warehouses);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteWarehouses(@PathVariable Integer id) {
        warehousesService.deleteWarehouses(id);
        return Result.success();
    }
}
