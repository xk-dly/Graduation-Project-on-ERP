package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.finance.service.FinanceReferenceService;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance/refs")
public class FinanceRefController {

    private final FinanceReferenceService referenceService;

    public FinanceRefController(FinanceReferenceService referenceService) {
        this.referenceService = referenceService;
    }

    @GetMapping("/sales-orders")
    @RequiresPermission("finance:receivable:list")
    public Result<List<Map<String, Object>>> salesOrders() {
        return Result.success(referenceService.salesOrders());
    }

    @GetMapping("/customers")
    @RequiresPermission("finance:receivable:list")
    public Result<List<Map<String, Object>>> customers() {
        return Result.success(referenceService.customers());
    }
}
