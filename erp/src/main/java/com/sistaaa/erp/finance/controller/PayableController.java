package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PayableDTO;
import com.sistaaa.erp.finance.service.PayableService;
import com.sistaaa.erp.finance.vo.PayableVO;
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
@RequestMapping("/api/finance/payables")
public class PayableController {

    private final PayableService payableService;

    public PayableController(PayableService payableService) {
        this.payableService = payableService;
    }

    @GetMapping
    @RequiresPermission("finance:payable:list")
    public Result<PageResult<PayableVO>> page(FinanceQueryDTO query) {
        return Result.success(payableService.pagePayables(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("finance:payable:list")
    public Result<PayableVO> detail(@PathVariable Long id) {
        return Result.success(payableService.getPayable(id));
    }

    @PostMapping
    @RequiresPermission("finance:payable:add")
    @OperationLog(module = "成本财务", action = "新增应付账")
    public Result<PayableVO> create(@Valid @RequestBody PayableDTO dto) {
        return Result.success(payableService.createPayable(dto));
    }

    @PostMapping("/from-purchase-order/{purchaseOrderId}")
    @RequiresPermission("finance:payable:add")
    @OperationLog(module = "成本财务", action = "采购订单生成应付")
    public Result<PayableVO> fromPurchaseOrder(@PathVariable Long purchaseOrderId) {
        return Result.success(payableService.createFromPurchaseOrder(purchaseOrderId));
    }

    @PostMapping("/from-purchase-inbound/{purchaseOrderId}")
    @RequiresPermission("finance:payable:add")
    @OperationLog(module = "成本财务", action = "按采购入库生成应付")
    public Result<PayableVO> fromPurchaseInbound(@PathVariable Long purchaseOrderId) {
        return Result.success(payableService.createFromPurchaseInbound(purchaseOrderId));
    }

    @PutMapping("/{id}")
    @RequiresPermission("finance:payable:edit")
    @OperationLog(module = "成本财务", action = "编辑应付账")
    public Result<PayableVO> update(@PathVariable Long id, @Valid @RequestBody PayableDTO dto) {
        return Result.success(payableService.updatePayable(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("finance:payable:delete")
    @OperationLog(module = "成本财务", action = "删除应付账")
    public Result<Void> delete(@PathVariable Long id) {
        payableService.deletePayable(id);
        return Result.success();
    }
}
