package com.sistaaa.erp.controller;


import com.sistaaa.erp.entity.Items;
import com.sistaaa.erp.service.IItemsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 物料表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/items")
public class ItemsController {

    @Autowired
    IItemsService itemsService;

    @GetMapping("/get")
    public Result<List<Items>> getItems() {
        return Result.success(itemsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addItems(@RequestBody Items items) {
        itemsService.addItems(items);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateItems(@RequestBody Items items) {
        itemsService.updateItems(items);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteItems(@PathVariable Integer id) {
        itemsService.deleteItems(id);
        return Result.success();
    }
}
