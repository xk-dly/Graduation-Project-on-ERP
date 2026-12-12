package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.ProductionReports;
import com.sistaaa.erp.service.IProductionReportsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 每日生产报表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/productionReports")
public class ProductionReportsController {

    @Autowired
    IProductionReportsService iProductionReportsService;

    @GetMapping("/get")
    public Result<List<ProductionReports>> getAllProductionReports() {
        return Result.success(iProductionReportsService.findAll());
    }

    @PostMapping("/add")
    public Result<List<ProductionReports>> addProductionReports(@RequestBody ProductionReports productionReports) {
        iProductionReportsService.addProductionReports(productionReports);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateProductionReports(@RequestBody ProductionReports productionReports) {
        iProductionReportsService.updateProductionReports(productionReports);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteProductionReports(@PathVariable Integer id) {
        iProductionReportsService.deleteProductionReports(id);
        return Result.success();
    }
}
