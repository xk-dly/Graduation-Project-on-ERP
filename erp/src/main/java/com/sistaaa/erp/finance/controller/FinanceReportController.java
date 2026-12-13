package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.finance.service.FinanceReportService;
import com.sistaaa.erp.finance.vo.FinanceCategoryVO;
import com.sistaaa.erp.finance.vo.FinanceMonthlyVO;
import com.sistaaa.erp.finance.vo.FinanceOverviewVO;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/finance/reports")
public class FinanceReportController {

    private final FinanceReportService reportService;

    public FinanceReportController(FinanceReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/overview")
    @RequiresPermission("finance:report:list")
    public Result<FinanceOverviewVO> overview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.overview(startDate, endDate));
    }

    @GetMapping("/monthly")
    @RequiresPermission("finance:report:list")
    public Result<List<FinanceMonthlyVO>> monthly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.monthly(startDate, endDate));
    }

    @GetMapping("/categories")
    @RequiresPermission("finance:report:list")
    public Result<List<FinanceCategoryVO>> categories(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(reportService.categories(startDate, endDate));
    }
}
