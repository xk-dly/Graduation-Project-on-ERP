package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.masterdata.dto.CategoryDTO;
import com.sistaaa.erp.masterdata.service.ItemCategoryService;
import com.sistaaa.erp.masterdata.vo.CategoryVO;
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

import java.util.List;

@RestController("masterdataCategoryController")
@RequestMapping("/api/masterdata/categories")
public class ItemCategoryController {

    private final ItemCategoryService categoryService;

    public ItemCategoryController(ItemCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @RequiresPermission("masterdata:category:list")
    public Result<List<CategoryVO>> tree() {
        return Result.success(categoryService.tree());
    }

    @PostMapping
    @RequiresPermission("masterdata:category:add")
    @OperationLog(module = "基础数据", action = "新增物料分类")
    public Result<CategoryVO> create(@Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.createCategory(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:category:edit")
    @OperationLog(module = "基础数据", action = "编辑物料分类")
    public Result<CategoryVO> update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.updateCategory(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:category:delete")
    @OperationLog(module = "基础数据", action = "删除物料分类")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
