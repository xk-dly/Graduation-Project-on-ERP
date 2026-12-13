package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseDTO;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.masterdata.vo.WarehouseVO;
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

@RestController("masterdataWarehouseController")
@RequestMapping("/api/masterdata/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    @RequiresPermission("masterdata:warehouse:list")
    public Result<PageResult<WarehouseVO>> page(PageQueryDTO query) {
        return Result.success(warehouseService.pageWarehouses(query));
    }

    @PostMapping
    @RequiresPermission("masterdata:warehouse:add")
    @OperationLog(module = "基础数据", action = "新增仓库")
    public Result<WarehouseVO> create(@Valid @RequestBody WarehouseDTO dto) {
        return Result.success(warehouseService.createWarehouse(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:warehouse:edit")
    @OperationLog(module = "基础数据", action = "编辑仓库")
    public Result<WarehouseVO> update(@PathVariable Long id, @Valid @RequestBody WarehouseDTO dto) {
        return Result.success(warehouseService.updateWarehouse(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:warehouse:delete")
    @OperationLog(module = "基础数据", action = "删除仓库")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return Result.success();
    }
}
