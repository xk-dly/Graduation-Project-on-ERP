package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.StockMovements;
import com.sistaaa.erp.service.IStockMovementsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 库存流水表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/stockMovements")
public class StockMovementsController {

    @Autowired
    IStockMovementsService stockMovementsService;

    @GetMapping("/get")
    public Result<List<StockMovements>> getAllStockMovements() {
        return Result.success(stockMovementsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addStockMovements(@RequestBody StockMovements stockMovements) {
        stockMovementsService.addStockMovements(stockMovements);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateStockMovements(@RequestBody StockMovements stockMovements) {
        stockMovementsService.updateStockMovements(stockMovements);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteStockMovements(@PathVariable Integer id) {
        stockMovementsService.deleteStockMovements(id);
        return Result.success();
    }
}
