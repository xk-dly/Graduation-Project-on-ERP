package com.sistaaa.erp.purchase.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.ReceiptDTO;
import com.sistaaa.erp.purchase.service.GoodsReceiptService;
import com.sistaaa.erp.purchase.vo.GoodsReceiptVO;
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
@RequestMapping("/api/purchase/receipts")
public class GoodsReceiptController {

    private final GoodsReceiptService receiptService;

    public GoodsReceiptController(GoodsReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @GetMapping
    @RequiresPermission("purchase:receipt:list")
    public Result<PageResult<GoodsReceiptVO>> page(PurchaseQueryDTO query) {
        return Result.success(receiptService.pageReceipts(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("purchase:receipt:list")
    public Result<GoodsReceiptVO> detail(@PathVariable Long id) {
        return Result.success(receiptService.getReceipt(id));
    }

    @PostMapping
    @RequiresPermission("purchase:receipt:add")
    @OperationLog(module = "采购管理", action = "登记到货验收")
    public Result<GoodsReceiptVO> create(@Valid @RequestBody ReceiptDTO dto) {
        return Result.success(receiptService.createReceipt(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("purchase:receipt:edit")
    @OperationLog(module = "采购管理", action = "编辑到货验收")
    public Result<GoodsReceiptVO> update(@PathVariable Long id, @Valid @RequestBody ReceiptDTO dto) {
        return Result.success(receiptService.updateReceipt(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("purchase:receipt:delete")
    @OperationLog(module = "采购管理", action = "删除到货验收")
    public Result<Void> delete(@PathVariable Long id) {
        receiptService.deleteReceipt(id);
        return Result.success();
    }

    @PostMapping("/{id}/complete")
    @RequiresPermission("purchase:receipt:complete")
    @OperationLog(module = "采购管理", action = "完成到货验收")
    public Result<GoodsReceiptVO> complete(@PathVariable Long id) {
        return Result.success(receiptService.completeReceipt(id));
    }

    @PostMapping("/{id}/cancel")
    @RequiresPermission("purchase:receipt:complete")
    @OperationLog(module = "采购管理", action = "取消到货验收")
    public Result<GoodsReceiptVO> cancel(@PathVariable Long id) {
        return Result.success(receiptService.cancelReceipt(id));
    }
}
