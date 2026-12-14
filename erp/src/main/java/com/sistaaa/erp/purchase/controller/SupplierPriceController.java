package com.sistaaa.erp.purchase.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.SupplierPriceDTO;
import com.sistaaa.erp.purchase.service.SupplierPriceService;
import com.sistaaa.erp.purchase.vo.SupplierCompareVO;
import com.sistaaa.erp.purchase.vo.SupplierPriceVO;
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

import java.util.List;

@RestController
@RequestMapping("/api/purchase/supplier-prices")
public class SupplierPriceController {

    private final SupplierPriceService priceService;

    public SupplierPriceController(SupplierPriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping
    @RequiresPermission("purchase:price:list")
    public Result<PageResult<SupplierPriceVO>> page(PurchaseQueryDTO query) {
        return Result.success(priceService.pagePrices(query));
    }

    @GetMapping("/history")
    @RequiresPermission("purchase:price:list")
    public Result<List<SupplierPriceVO>> history(@RequestParam Long supplierId,
                                                 @RequestParam Long itemId) {
        return Result.success(priceService.history(supplierId, itemId));
    }

    @GetMapping("/compare")
    @RequiresPermission("purchase:price:list")
    public Result<List<SupplierCompareVO>> compare(@RequestParam Long itemId) {
        return Result.success(priceService.compare(itemId));
    }

    @PostMapping
    @RequiresPermission("purchase:price:add")
    @OperationLog(module = "采购管理", action = "新增历史价格")
    public Result<SupplierPriceVO> create(@Valid @RequestBody SupplierPriceDTO dto) {
        return Result.success(priceService.createPrice(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("purchase:price:edit")
    @OperationLog(module = "采购管理", action = "编辑历史价格")
    public Result<SupplierPriceVO> update(@PathVariable Long id,
                                          @Valid @RequestBody SupplierPriceDTO dto) {
        return Result.success(priceService.updatePrice(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("purchase:price:delete")
    @OperationLog(module = "采购管理", action = "删除历史价格")
    public Result<Void> delete(@PathVariable Long id) {
        priceService.deletePrice(id);
        return Result.success();
    }
}
