package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.WoItems;
import com.sistaaa.erp.service.IWoItemsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 生产工单明细表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/woItems")
public class WoItemsController {

    @Autowired
    IWoItemsService woItemsService;

    @GetMapping("/get")
    public Result<List<WoItems>> getWoItems() {
        return Result.success(woItemsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addWoItems(@RequestBody WoItems woItems) {
        woItemsService.addWoItems(woItems);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateWoItems(@RequestBody WoItems woItems) {
        woItemsService.updateWoItems(woItems);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteWoItems(@PathVariable Integer id) {
        woItemsService.deleteWoItems(id);
        return Result.success();
    }
}
