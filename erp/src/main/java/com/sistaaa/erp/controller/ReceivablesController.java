package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Receivables;
import com.sistaaa.erp.service.IReceivablesService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 应收账款表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/receivables")
public class ReceivablesController {

    @Autowired
    IReceivablesService receivablesService;

    @GetMapping("/get")
    public Result<List<Receivables>> getAllReceivables() {
        return Result.success(receivablesService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addReceivables(@RequestBody Receivables receivables) {
        receivablesService.addReceivables(receivables);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateReceivables(@RequestBody Receivables receivables) {
        receivablesService.updateReceivables(receivables);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteReceivables(@PathVariable Integer id) {
        receivablesService.deleteReceivables(id);
        return Result.success();
    }
}
