package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Bom;
import com.sistaaa.erp.service.IBomService;
import com.sistaaa.erp.utils.Result;
import com.sistaaa.erp.vo.BomItemsVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * BOM 表（父件与子件的关系） 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/bom")
public class BomController {

    @Autowired
    IBomService bomService;

    @GetMapping("/get")
    public Result<List<BomItemsVo>> getAllBom() {
        return Result.success(bomService.getAll());
    }

    @PostMapping("/add")
    public Result<Void> addBom(@RequestBody Bom bom) {
        bomService.addBom(bom);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateBom(@RequestBody Bom bom) {
        bomService.updateBom(bom);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteBom(@PathVariable Integer id) {
        bomService.deleteBom(id);
        return Result.success();
    }

}
