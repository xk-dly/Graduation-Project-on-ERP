package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.masterdata.dto.CategoryDTO;
import com.sistaaa.erp.masterdata.entity.ItemCategory;
import com.sistaaa.erp.masterdata.vo.CategoryVO;

import java.util.List;

public interface ItemCategoryService extends IService<ItemCategory> {

    List<CategoryVO> tree();

    CategoryVO createCategory(CategoryDTO dto);

    CategoryVO updateCategory(Long id, CategoryDTO dto);

    void deleteCategory(Long id);
}
