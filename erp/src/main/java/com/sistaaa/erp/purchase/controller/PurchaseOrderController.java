package com.sistaaa.erp.purchase.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.service.PayableService;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.OrderChangeDTO;
import com.sistaaa.erp.purchase.dto.OrderDTO;
import com.sistaaa.erp.purchase.dto.OrderInboundDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.service.PurchaseInboundService;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.purchase.vo.OrderChangeVO;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchase")
public class PurchaseOrderController {

    private final PurchaseOrderService orderService;
    private final PayableService payableService;
    private final PurchaseInboundService purchaseInboundService;

    public PurchaseOrderController(PurchaseOrderService orderService,
                                   PayableService payableService,
                                   PurchaseInboundService purchaseInboundService) {
        this.orderService = orderService;
        this.payableService = payableService;
        this.purchaseInboundService = purchaseInboundService;
    }

    @GetMapping("/orders")
    @RequiresPermission("purchase:order:list")
    public Result<PageResult<PurchaseOrderVO>> page(PurchaseQueryDTO query) {
        PageResult<PurchaseOrderVO> page = orderService.pageOrders(query);
        payableService.fillOrderInboundInfo(page.getList());
        return Result.success(page);
    }

    @GetMapping("/orders/{id}")
    @RequiresPermission("purchase:order:list")
    public Result<PurchaseOrderVO> detail(@PathVariable Long id) {
        PurchaseOrderVO vo = orderService.getOrder(id);
        payableService.fillOrderInboundInfo(java.util.List.of(vo));
        return Result.success(vo);
    }

    @PostMapping("/orders")
    @RequiresPermission("purchase:order:add")
    @OperationLog(module = "采购管理", action = "新增采购订单")
    public Result<PurchaseOrderVO> create(@Valid @RequestBody OrderDTO dto) {
        return Result.success(orderService.createOrder(dto));
    }

    @PutMapping("/orders/{id}")
    @RequiresPermission("purchase:order:edit")
    @OperationLog(module = "采购管理", action = "编辑采购订单")
    public Result<PurchaseOrderVO> update(@PathVariable Long id, @Valid @RequestBody OrderDTO dto) {
        return Result.success(orderService.updateOrder(id, dto));
    }

    @DeleteMapping("/orders/{id}")
    @RequiresPermission("purchase:order:delete")
    @OperationLog(module = "采购管理", action = "删除采购订单")
    public Result<Void> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success();
    }

    @PostMapping("/orders/{id}/confirm")
    @RequiresPermission("purchase:order:confirm")
    @OperationLog(module = "采购管理", action = "确认采购订单")
    public Result<PurchaseOrderVO> confirm(@PathVariable Long id,
                                           @RequestParam(required = false) Boolean generatePayable) {
        PurchaseOrderVO vo = orderService.confirmOrder(id);
        if (Boolean.TRUE.equals(generatePayable)) {
            payableService.createFromPurchaseOrderIfAbsent(id);
        }
        return Result.success(vo);
    }

    @PostMapping("/orders/{id}/inbound")
    @RequiresPermission("purchase:receipt:add")
    @OperationLog(module = "采购管理", action = "采购订单快捷入库")
    public Result<com.sistaaa.erp.inventory.vo.InboundOrderVO> inbound(
            @PathVariable Long id,
            @Valid @RequestBody OrderInboundDTO dto) {
        return Result.success(purchaseInboundService.inboundOrder(id, dto));
    }

    @PostMapping("/orders/{id}/cancel")
    @RequiresPermission("purchase:order:confirm")
    @OperationLog(module = "采购管理", action = "取消采购订单")
    public Result<PurchaseOrderVO> cancel(@PathVariable Long id) {
        return Result.success(orderService.cancelOrder(id));
    }

    @GetMapping("/order-changes")
    @RequiresPermission("purchase:order:list")
    public Result<PageResult<OrderChangeVO>> pageChanges(PurchaseQueryDTO query) {
        return Result.success(orderService.pageChanges(query));
    }

    @PostMapping("/order-changes")
    @RequiresPermission("purchase:order:change")
    @OperationLog(module = "采购管理", action = "发起采购订单变更")
    public Result<OrderChangeVO> createChange(@Valid @RequestBody OrderChangeDTO dto) {
        return Result.success(orderService.createChange(dto));
    }

    @PostMapping("/order-changes/{id}/audit")
    @RequiresPermission("purchase:order:change")
    @OperationLog(module = "采购管理", action = "审批采购订单变更")
    public Result<OrderChangeVO> auditChange(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        return Result.success(orderService.auditChange(id, dto));
    }
}
