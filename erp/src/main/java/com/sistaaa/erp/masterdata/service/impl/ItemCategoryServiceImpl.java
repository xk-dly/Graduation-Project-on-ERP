package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.CategoryDTO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.ItemCategory;
import com.sistaaa.erp.masterdata.mapper.ItemCategoryMapper;
import com.sistaaa.erp.masterdata.mapper.ItemMapper;
import com.sistaaa.erp.masterdata.service.ItemCategoryService;
import com.sistaaa.erp.masterdata.vo.CategoryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemCategoryServiceImpl extends ServiceImpl<ItemCategoryMapper, ItemCategory>
        implements ItemCategoryService {

    private final ItemMapper itemMapper;

    public ItemCategoryServiceImpl(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    @Override
    public List<CategoryVO> tree() {
        List<ItemCategory> all = list(new QueryWrapper<ItemCategory>().orderByAsc("sort_order", "id"));
        Map<Long, CategoryVO> map = new LinkedHashMap<>();
        for (ItemCategory category : all) {
            map.put(category.getId(), toVO(category));
        }
        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO vo : map.values()) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0 || !map.containsKey(parentId)) {
                roots.add(vo);
            } else {
                CategoryVO parent = map.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public CategoryVO createCategory(CategoryDTO dto) {
        if (count(new QueryWrapper<ItemCategory>().eq("category_code", dto.getCategoryCode())) > 0) {
            throw new ServiceException("分类编码已存在");
        }
        ItemCategory parent = checkParent(dto.getParentId());
        ItemCategory category = new ItemCategory();
        category.setRecordId(RecordIdGenerator.generate("item_categories", dto.getCategoryCode()));
        category.setParentId(dto.getParentId());
        category.setCategoryCode(dto.getCategoryCode());
        category.setCategoryName(dto.getCategoryName());
        category.setLevel(parent == null ? 1 : (parent.getLevel() == null ? 1 : parent.getLevel()) + 1);
        category.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        category.setRemark(dto.getRemark());
        save(category);
        return toVO(category);
    }

    @Override
    @Transactional
    public CategoryVO updateCategory(Long id, CategoryDTO dto) {
        ItemCategory category = getById(id);
        if (category == null) {
            throw new ServiceException("分类不存在");
        }
        if (!category.getCategoryCode().equals(dto.getCategoryCode())
                && count(new QueryWrapper<ItemCategory>().eq("category_code", dto.getCategoryCode())) > 0) {
            throw new ServiceException("分类编码已存在");
        }
        if (dto.getParentId() != null && dto.getParentId().equals(id)) {
            throw new ServiceException("上级分类不能是自己");
        }
        ItemCategory parent = checkParent(dto.getParentId());
        category.setParentId(dto.getParentId());
        category.setCategoryCode(dto.getCategoryCode());
        category.setCategoryName(dto.getCategoryName());
        category.setLevel(parent == null ? 1 : (parent.getLevel() == null ? 1 : parent.getLevel()) + 1);
        category.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        category.setRemark(dto.getRemark());
        updateById(category);
        return toVO(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("分类不存在");
        }
        if (count(new QueryWrapper<ItemCategory>().eq("parent_id", id)) > 0) {
            throw new ServiceException("存在下级分类，不能删除");
        }
        if (itemMapper.selectCount(new QueryWrapper<Item>().eq("category_id", id)) > 0) {
            throw new ServiceException("分类下还有物料，不能删除");
        }
        removeById(id);
    }

    private ItemCategory checkParent(Long parentId) {
        if (parentId == null || parentId == 0) {
            return null;
        }
        ItemCategory parent = getById(parentId);
        if (parent == null) {
            throw new ServiceException("上级分类不存在");
        }
        return parent;
    }

    private CategoryVO toVO(ItemCategory category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setRecordId(category.getRecordId());
        vo.setParentId(category.getParentId());
        vo.setCategoryCode(category.getCategoryCode());
        vo.setCategoryName(category.getCategoryName());
        vo.setLevel(category.getLevel());
        vo.setSortOrder(category.getSortOrder());
        vo.setStatus(category.getStatus());
        vo.setRemark(category.getRemark());
        return vo;
    }
}
