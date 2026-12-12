package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.SoItems;
import com.sistaaa.erp.service.ISoItemsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 销售订单明细表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/soItems")
public class SoItemsController {

    @Autowired
    ISoItemsService soItemsService;

    @GetMapping("/get")
    public Result<List<SoItems>> getAllSoItems() {
        return Result.success(soItemsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addSoItems(@RequestBody SoItems soItems) {
        soItemsService.addSoItems(soItems);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateSoItems(@RequestBody SoItems soItems) {
        soItemsService.updateSoItems(soItems);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSoItems(@PathVariable Integer id) {
        soItemsService.deleteSoItems(id);
        return Result.success();
    }
}
