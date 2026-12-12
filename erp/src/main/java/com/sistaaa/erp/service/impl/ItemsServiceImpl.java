package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Items;
import com.sistaaa.erp.mapper.ItemsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IItemsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 物料表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class ItemsServiceImpl extends ServiceImpl<ItemsMapper, Items> implements IItemsService {

    @Autowired
    private ItemsMapper itemsMapper;

    @Override
    public List<Items> findAll() {
        return list();
    }

    @Override
    public boolean addItems(Items items) {
        return save(items);
    }

    @Override
    public boolean updateItems(Items items) {
        if (items.getItemId() == null) {
            throw new ServiceException("物料ID不能为空");
        }
        return updateById(items);
    }

    @Override
    public boolean deleteItems(Integer id) {
        return removeById(id);
    }


}
