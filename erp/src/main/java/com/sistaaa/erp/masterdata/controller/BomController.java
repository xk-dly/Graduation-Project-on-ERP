package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.BatchIdsDTO;
import com.sistaaa.erp.masterdata.dto.BomDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.service.BomService;
import com.sistaaa.erp.masterdata.vo.BomVO;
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

@RestController("masterdataBomController")
@RequestMapping("/api/masterdata/boms")
public class BomController {

    private final BomService bomService;

    public BomController(BomService bomService) {
        this.bomService = bomService;
    }

    @GetMapping
    @RequiresPermission("masterdata:bom:list")
    public Result<PageResult<BomVO>> page(PageQueryDTO query) {
        return Result.success(bomService.pageBoms(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("masterdata:bom:list")
    public Result<BomVO> get(@PathVariable Long id) {
        return Result.success(bomService.getBom(id));
    }

    @PostMapping
    @RequiresPermission("masterdata:bom:add")
    @OperationLog(module = "基础数据", action = "新增 BOM")
    public Result<BomVO> create(@Valid @RequestBody BomDTO dto) {
        return Result.success(bomService.createBom(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:bom:edit")
    @OperationLog(module = "基础数据", action = "编辑 BOM")
    public Result<BomVO> update(@PathVariable Long id, @Valid @RequestBody BomDTO dto) {
        return Result.success(bomService.updateBom(id, dto));
    }

    @PostMapping("/batch-delete")
    @RequiresPermission("masterdata:bom:delete")
    @OperationLog(module = "基础数据", action = "批量删除 BOM")
    public Result<Void> batchDelete(@Valid @RequestBody BatchIdsDTO dto) {
        bomService.batchDelete(dto.getIds());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:bom:delete")
    @OperationLog(module = "基础数据", action = "删除 BOM")
    public Result<Void> delete(@PathVariable Long id) {
        bomService.deleteBom(id);
        return Result.success();
    }
}
