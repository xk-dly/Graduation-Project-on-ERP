package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.OrderCosts;
import com.sistaaa.erp.service.IOrderCostsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 订单成本核算表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/orderCosts")
public class OrderCostsController {

    @Autowired
    IOrderCostsService orderCostsService;

    @GetMapping("/get")
    public Result<List<OrderCosts>> getOrderCosts() {
        return Result.success(orderCostsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addOrderCosts(@RequestBody OrderCosts orderCosts) {
        orderCostsService.addOrderCosts(orderCosts);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateOrderCosts(@RequestBody OrderCosts orderCosts) {
        orderCostsService.updateOrderCosts(orderCosts);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteOrderCosts(@PathVariable Integer id) {
        orderCostsService.deleteOrderCosts(id);
        return Result.success();
    }
}
