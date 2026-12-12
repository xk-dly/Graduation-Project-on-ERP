package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Payables;
import com.sistaaa.erp.service.IPayablesService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 应付账款表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/payables")
public class PayablesController {

    @Autowired
    IPayablesService payablesService;

    @GetMapping("/get")
    public Result<List<Payables>> getPayables() {
        return Result.success(payablesService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addPayables(@RequestBody Payables payables) {
        payablesService.addPayables(payables);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updatePayables(@RequestBody Payables payables) {
        payablesService.updatePayables(payables);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePayables(@PathVariable Integer id) {
        payablesService.deletePayables(id);
        return Result.success();
    }
}
