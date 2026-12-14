package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.BatchIdsDTO;
import com.sistaaa.erp.masterdata.dto.ItemDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.vo.ImportResultVO;
import com.sistaaa.erp.masterdata.vo.ItemVO;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController("masterdataItemController")
@RequestMapping("/api/masterdata/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    @RequiresPermission("masterdata:item:list")
    public Result<PageResult<ItemVO>> page(PageQueryDTO query) {
        return Result.success(itemService.pageItems(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("masterdata:item:list")
    public Result<ItemVO> get(@PathVariable Long id) {
        return Result.success(itemService.getItem(id));
    }

    @PostMapping
    @RequiresPermission("masterdata:item:add")
    @OperationLog(module = "基础数据", action = "新增物料")
    public Result<ItemVO> create(@Valid @RequestBody ItemDTO dto) {
        return Result.success(itemService.createItem(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:item:edit")
    @OperationLog(module = "基础数据", action = "编辑物料")
    public Result<ItemVO> update(@PathVariable Long id, @Valid @RequestBody ItemDTO dto) {
        return Result.success(itemService.updateItem(id, dto));
    }

    @PostMapping("/batch-delete")
    @RequiresPermission("masterdata:item:delete")
    @OperationLog(module = "基础数据", action = "批量删除物料")
    public Result<Void> batchDelete(@Valid @RequestBody BatchIdsDTO dto) {
        itemService.batchDelete(dto.getIds());
        return Result.success();
    }

    @PostMapping("/batch-status")
    @RequiresPermission("masterdata:item:edit")
    @OperationLog(module = "基础数据", action = "批量启停物料")
    public Result<Void> batchStatus(@Valid @RequestBody BatchIdsDTO dto) {
        itemService.batchStatus(dto.getIds(), dto.getStatus());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:item:delete")
    @OperationLog(module = "基础数据", action = "删除物料")
    public Result<Void> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return Result.success();
    }

    @GetMapping("/import/template")
    @RequiresPermission("masterdata:item:import")
    public void template(HttpServletResponse response) throws IOException {
        itemService.downloadTemplate(response);
    }

    @PostMapping("/import")
    @RequiresPermission("masterdata:item:import")
    @OperationLog(module = "基础数据", action = "批量导入物料")
    public Result<ImportResultVO> importItems(@RequestPart("file") MultipartFile file) {
        return Result.success(itemService.importItems(file, LoginUserContext.getUserIdOrNull()));
    }
}
