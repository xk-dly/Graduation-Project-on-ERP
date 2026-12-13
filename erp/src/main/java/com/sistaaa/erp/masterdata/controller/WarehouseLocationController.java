package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseLocationDTO;
import com.sistaaa.erp.masterdata.service.WarehouseLocationService;
import com.sistaaa.erp.masterdata.vo.WarehouseLocationVO;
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

@RestController("masterdataWarehouseLocationController")
@RequestMapping("/api/masterdata/warehouse-locations")
public class WarehouseLocationController {

    private final WarehouseLocationService locationService;

    public WarehouseLocationController(WarehouseLocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    @RequiresPermission("masterdata:location:list")
    public Result<PageResult<WarehouseLocationVO>> page(PageQueryDTO query) {
        return Result.success(locationService.pageLocations(query));
    }

    @PostMapping
    @RequiresPermission("masterdata:location:add")
    @OperationLog(module = "基础数据", action = "新增库位")
    public Result<WarehouseLocationVO> create(@Valid @RequestBody WarehouseLocationDTO dto) {
        return Result.success(locationService.createLocation(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:location:edit")
    @OperationLog(module = "基础数据", action = "编辑库位")
    public Result<WarehouseLocationVO> update(@PathVariable Long id, @Valid @RequestBody WarehouseLocationDTO dto) {
        return Result.success(locationService.updateLocation(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:location:delete")
    @OperationLog(module = "基础数据", action = "删除库位")
    public Result<Void> delete(@PathVariable Long id) {
        locationService.deleteLocation(id);
        return Result.success();
    }
}
