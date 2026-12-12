package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Warehouses;
import com.sistaaa.erp.mapper.WarehousesMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IWarehousesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 仓库表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class WarehousesServiceImpl extends ServiceImpl<WarehousesMapper, Warehouses> implements IWarehousesService {

    @Override
    public List<Warehouses> findAll() {
        return list();
    }

    @Override
    public boolean addWarehouses(Warehouses warehouses) {
        return save(warehouses);
    }

    @Override
    public boolean updateWarehouses(Warehouses warehouses) {
        if (warehouses.getWarehouseId() == null) {
            throw new ServiceException("仓库ID不能为空");
        }
        return updateById(warehouses);
    }

    @Override
    public boolean deleteWarehouses(Integer id) {
        return removeById(id);
    }
}
