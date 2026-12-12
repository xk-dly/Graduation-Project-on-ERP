package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.PoItems;
import com.sistaaa.erp.service.IPoItemsService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 采购订单明细表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/poItems")
public class PoItemsController {

    @Autowired
    IPoItemsService iPoItemsService;

    @GetMapping("/get")
    public Result<List<PoItems>> getAllPoItems() {
        return Result.success(iPoItemsService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addPoItems(@RequestBody PoItems poItems) {
        iPoItemsService.addPoItems(poItems);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updatePoItems(@RequestBody PoItems poItems) {
        iPoItemsService.updatePoItems(poItems);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePoItems(@PathVariable Integer id) {
        iPoItemsService.deletePoItems(id);
        return Result.success();
    }
}
