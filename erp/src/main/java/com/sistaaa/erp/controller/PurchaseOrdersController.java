package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.PurchaseOrders;
import com.sistaaa.erp.service.IPurchaseOrdersService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 采购订单表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/purchaseOrders")
public class PurchaseOrdersController {

    @Autowired
    IPurchaseOrdersService iPurchaseOrdersService;

    @GetMapping("/get")
    public Result<List<PurchaseOrders>> getAllPurchaseOrders() {
        return Result.success(iPurchaseOrdersService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addPurchaseOrders(@RequestBody PurchaseOrders purchaseOrders) {
        iPurchaseOrdersService.addPurchaseOrders(purchaseOrders);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updatePurchaseOrders(@RequestBody PurchaseOrders purchaseOrders) {
        iPurchaseOrdersService.updatePurchaseOrders(purchaseOrders);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePurchaseOrders(@PathVariable Integer id) {
        iPurchaseOrdersService.deletePurchaseOrders(id);
        return Result.success();
    }
}
