package com.sistaaa.erp.production.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.ReportDTO;
import com.sistaaa.erp.production.service.ProductionReportService;
import com.sistaaa.erp.production.vo.ProductionReportVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production/reports")
public class ProductionReportController {

    private final ProductionReportService reportService;

    public ProductionReportController(ProductionReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @RequiresPermission("production:report:list")
    public Result<PageResult<ProductionReportVO>> page(ProductionQueryDTO query) {
        return Result.success(reportService.pageReports(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("production:report:list")
    public Result<ProductionReportVO> detail(@PathVariable Long id) {
        return Result.success(reportService.getReport(id));
    }

    @PostMapping
    @RequiresPermission("production:report:add")
    @OperationLog(module = "生产管理", action = "新增报工")
    public Result<ProductionReportVO> create(@Valid @RequestBody ReportDTO dto) {
        return Result.success(reportService.createReport(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("production:report:edit")
    @OperationLog(module = "生产管理", action = "编辑报工")
    public Result<ProductionReportVO> update(@PathVariable Long id, @Valid @RequestBody ReportDTO dto) {
        return Result.success(reportService.updateReport(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("production:report:delete")
    @OperationLog(module = "生产管理", action = "删除报工")
    public Result<Void> delete(@PathVariable Long id) {
        reportService.deleteReport(id);
        return Result.success();
    }
}
