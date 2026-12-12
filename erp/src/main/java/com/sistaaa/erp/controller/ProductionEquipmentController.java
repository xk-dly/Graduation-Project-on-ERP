package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.ProductionEquipment;
import com.sistaaa.erp.service.IProductionEquipmentService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 生产工具设备表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/productionEquipment")
public class ProductionEquipmentController {

    @Autowired
    IProductionEquipmentService productionEquipmentService;

    @GetMapping("/get")
    public Result<List<ProductionEquipment>> getAll() {
        return Result.success(productionEquipmentService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody ProductionEquipment productionEquipment) {
        productionEquipmentService.addProductionEquipment(productionEquipment);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody ProductionEquipment productionEquipment) {
        productionEquipmentService.updateProductionEquipment(productionEquipment);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        productionEquipmentService.deleteProductionEquipment(id);
        return Result.success();
    }

}
