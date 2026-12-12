package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.WorkOrders;
import com.sistaaa.erp.service.IWorkOrdersService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 生产工单表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/workOrders")
public class WorkOrdersController {

    @Autowired
    IWorkOrdersService iWorkOrdersService;

    @GetMapping("/get")
    public Result<List<WorkOrders>> getAllWorkOrders() {
        return Result.success(iWorkOrdersService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addWorkOrders(@RequestBody WorkOrders workOrders) {
        iWorkOrdersService.addWorkOrders(workOrders);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateWorkOrders(@RequestBody WorkOrders workOrders) {
        iWorkOrdersService.updateWorkOrders(workOrders);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteWorkOrders(@PathVariable Integer id) {
        iWorkOrdersService.deleteWorkOrders(id);
        return Result.success();
    }
}
