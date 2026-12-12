package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.ProductionLog;
import com.sistaaa.erp.service.IProductionLogService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 员工生产记录表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/productionLog")
public class ProductionLogController {

    @Autowired
    IProductionLogService iProductionLogService;

    @GetMapping("/get")
    public Result<List<ProductionLog>> getAllLogs() {
        return Result.success(iProductionLogService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addLog(@RequestBody ProductionLog productionLog) {
        iProductionLogService.addProductionLog(productionLog);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateLog(@RequestBody ProductionLog productionLog) {
        iProductionLogService.updateProductionLog(productionLog);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteLog(@PathVariable Integer id) {
        iProductionLogService.deleteProductionLog(id);
        return Result.success();
    }
}
