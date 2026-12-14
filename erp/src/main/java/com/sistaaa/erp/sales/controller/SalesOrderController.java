package com.sistaaa.erp.sales.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.sales.dto.SalesEstimateDTO;
import com.sistaaa.erp.sales.dto.SalesOrderDTO;
import com.sistaaa.erp.sales.dto.ShipDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.service.SalesEstimateService;
import com.sistaaa.erp.sales.service.SalesOrderService;
import com.sistaaa.erp.sales.vo.SalesEstimateVO;
import com.sistaaa.erp.sales.vo.SalesOrderVO;
import com.sistaaa.erp.sales.vo.SalesProfitTrendVO;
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
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales/orders")
public class SalesOrderController {

    private final SalesOrderService orderService;
    private final SalesEstimateService estimateService;

    public SalesOrderController(SalesOrderService orderService,
                                SalesEstimateService estimateService) {
        this.orderService = orderService;
        this.estimateService = estimateService;
    }

    @GetMapping
    @RequiresPermission("sales:order:list")
    public Result<PageResult<SalesOrderVO>> page(SalesQueryDTO query) {
        return Result.success(orderService.pageOrders(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("sales:order:list")
    public Result<SalesOrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getOrder(id));
    }

    @PostMapping("/estimate")
    @RequiresPermission("sales:order:add")
    public Result<SalesEstimateVO> estimate(@Valid @RequestBody SalesEstimateDTO dto) {
        return Result.success(estimateService.estimate(dto));
    }

    @PostMapping
    @RequiresPermission("sales:order:add")
    @OperationLog(module = "销售管理", action = "新增销售订单")
    public Result<SalesOrderVO> create(@Valid @RequestBody SalesOrderDTO dto) {
        return Result.success(orderService.createOrder(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("sales:order:edit")
    @OperationLog(module = "销售管理", action = "编辑销售订单")
    public Result<SalesOrderVO> update(@PathVariable Long id, @Valid @RequestBody SalesOrderDTO dto) {
        return Result.success(orderService.updateOrder(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("sales:order:delete")
    @OperationLog(module = "销售管理", action = "删除销售订单")
    public Result<Void> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    @RequiresPermission("sales:order:confirm")
    @OperationLog(module = "销售管理", action = "确认销售订单")
    public Result<SalesOrderVO> confirm(@PathVariable Long id,
                                        @RequestParam(required = false) Boolean generateReceivable) {
        return Result.success(orderService.confirmOrder(id, generateReceivable));
    }

    @PostMapping("/{id}/ship")
    @RequiresPermission("sales:order:confirm")
    @OperationLog(module = "销售管理", action = "销售订单发货")
    public Result<SalesOrderVO> ship(@PathVariable Long id, @RequestBody(required = false) ShipDTO dto) {
        return Result.success(orderService.shipOrder(id, dto));
    }

    @GetMapping("/profit-trend")
    @RequiresPermission("sales:order:list")
    public Result<List<SalesProfitTrendVO>> profitTrend(@RequestParam(required = false) Integer months) {
        return Result.success(orderService.profitTrend(months));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("sales:order:confirm")
    @OperationLog(module = "销售管理", action = "取消销售订单")
    public Result<SalesOrderVO> cancel(@PathVariable Long id) {
        return Result.success(orderService.cancelOrder(id));
    }
}
