package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Suppliers;
import com.sistaaa.erp.service.ISuppliersService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 供应商表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/suppliers")
public class SuppliersController {

    @Autowired
    ISuppliersService suppliersService;

    @GetMapping("/get")
    public Result<List<Suppliers>> getAllSuppliers() {
        return Result.success(suppliersService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addSuppliers(@RequestBody Suppliers suppliers) {
        suppliersService.addSuppliers(suppliers);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateSuppliers(@RequestBody Suppliers suppliers) {
        suppliersService.updateSuppliers(suppliers);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSuppliers(@PathVariable Integer id) {
        suppliersService.deleteSuppliers(id);
        return Result.success();
    }
}
