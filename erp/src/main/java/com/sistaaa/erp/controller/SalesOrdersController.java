package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.SalesOrders;
import com.sistaaa.erp.service.ISalesOrdersService;
import com.sistaaa.erp.utils.Result;
import com.sistaaa.erp.vo.soiVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 销售订单表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/salesOrders")
public class SalesOrdersController {

    @Autowired
    ISalesOrdersService salesOrdersService;

    @GetMapping("/get")
    public Result<List<soiVO>> findAllSalesOrdersItems() {
        return Result.success(salesOrdersService.findAllSalesOrdersItems());
    }

    @PostMapping("/add")
    public Result<Void> addSalesOrders(@RequestBody SalesOrders salesOrders) {
        salesOrdersService.addSalesOrders(salesOrders);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateSalesOrders(@RequestBody SalesOrders salesOrders) {
        salesOrdersService.updateSalesOrders(salesOrders);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSalesOrders(@PathVariable Integer id) {
        salesOrdersService.deleteSalesOrders(id);
        return Result.success();
    }

}
