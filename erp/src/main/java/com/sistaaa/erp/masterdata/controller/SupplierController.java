package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.SupplierDTO;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.masterdata.vo.SupplierVO;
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

@RestController("masterdataSupplierController")
@RequestMapping("/api/masterdata/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    @RequiresPermission("masterdata:supplier:list")
    public Result<PageResult<SupplierVO>> page(PageQueryDTO query) {
        return Result.success(supplierService.pageSuppliers(query));
    }

    @PostMapping
    @RequiresPermission("masterdata:supplier:add")
    @OperationLog(module = "基础数据", action = "新增供应商")
    public Result<SupplierVO> create(@Valid @RequestBody SupplierDTO dto) {
        return Result.success(supplierService.createSupplier(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:supplier:edit")
    @OperationLog(module = "基础数据", action = "编辑供应商")
    public Result<SupplierVO> update(@PathVariable Long id, @Valid @RequestBody SupplierDTO dto) {
        return Result.success(supplierService.updateSupplier(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:supplier:delete")
    @OperationLog(module = "基础数据", action = "删除供应商")
    public Result<Void> delete(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return Result.success();
    }
}
