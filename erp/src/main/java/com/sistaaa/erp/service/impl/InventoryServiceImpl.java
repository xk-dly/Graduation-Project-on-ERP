package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Inventory;
import com.sistaaa.erp.mapper.InventoryMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IInventoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 实时库存表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements IInventoryService {

    @Override
    public List<Inventory> findAll() {
        return list();
    }

    @Override
    public boolean addInventory(Inventory inventory) {
        return save(inventory);
    }

    @Override
    public boolean updateInventory(Inventory inventory) {
        if (inventory.getInventoryId() == null) {
            throw new ServiceException("库存ID不能为空");
        }
        return updateById(inventory);
    }

    @Override
    public boolean deleteInventory(Integer id) {
        return removeById(id);
    }
}
