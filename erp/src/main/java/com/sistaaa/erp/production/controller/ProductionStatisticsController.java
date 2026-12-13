package com.sistaaa.erp.production.controller;

import com.sistaaa.erp.production.service.ProductionStatisticsService;
import com.sistaaa.erp.production.vo.EmployeeOutputVO;
import com.sistaaa.erp.production.vo.EquipmentOutputVO;
import com.sistaaa.erp.production.vo.ProductionDailyVO;
import com.sistaaa.erp.production.vo.ProductionOverviewVO;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;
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
@RequestMapping("/api/production/statistics")
public class ProductionStatisticsController {

    private final ProductionStatisticsService statisticsService;

    public ProductionStatisticsController(ProductionStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    @RequiresPermission("production:statistics:list")
    public Result<ProductionOverviewVO> overview() {
        return Result.success(statisticsService.overview());
    }

    @GetMapping("/progress")
    @RequiresPermission("production:statistics:list")
    public Result<List<WorkOrderProgressVO>> progress() {
        return Result.success(statisticsService.progress());
    }

    @GetMapping("/equipment")
    @RequiresPermission("production:statistics:list")
    public Result<List<EquipmentOutputVO>> equipment(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.equipmentOutput(startDate, endDate));
    }

    @GetMapping("/employees")
    @RequiresPermission("production:statistics:list")
    public Result<List<EmployeeOutputVO>> employees(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.employeeOutput(startDate, endDate));
    }

    @GetMapping("/daily")
    @RequiresPermission("production:statistics:list")
    public Result<List<ProductionDailyVO>> daily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.daily(startDate, endDate));
    }
}
