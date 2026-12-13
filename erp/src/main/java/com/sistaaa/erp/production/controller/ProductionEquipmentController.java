package com.sistaaa.erp.production.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.EquipmentDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.service.ProductionEquipmentService;
import com.sistaaa.erp.production.vo.EquipmentVO;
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

@RestController("productionEquipmentManageController")
@RequestMapping("/api/production/equipment")
public class ProductionEquipmentController {

    private final ProductionEquipmentService equipmentService;

    public ProductionEquipmentController(ProductionEquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    @RequiresPermission("production:equipment:list")
    public Result<PageResult<EquipmentVO>> page(ProductionQueryDTO query) {
        return Result.success(equipmentService.pageEquipments(query));
    }

    @PostMapping
    @RequiresPermission("production:equipment:add")
    @OperationLog(module = "生产管理", action = "新增设备")
    public Result<EquipmentVO> create(@Valid @RequestBody EquipmentDTO dto) {
        return Result.success(equipmentService.createEquipment(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("production:equipment:edit")
    @OperationLog(module = "生产管理", action = "编辑设备")
    public Result<EquipmentVO> update(@PathVariable Long id, @Valid @RequestBody EquipmentDTO dto) {
        return Result.success(equipmentService.updateEquipment(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("production:equipment:delete")
    @OperationLog(module = "生产管理", action = "删除设备")
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return Result.success();
    }
}
