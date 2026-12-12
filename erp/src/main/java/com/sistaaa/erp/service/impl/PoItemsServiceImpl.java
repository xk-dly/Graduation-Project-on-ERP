package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.PoItems;
import com.sistaaa.erp.mapper.PoItemsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IPoItemsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 采购订单明细表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class PoItemsServiceImpl extends ServiceImpl<PoItemsMapper, PoItems> implements IPoItemsService {

    @Override
    public List<PoItems> findAll() {
        return list();
    }

    @Override
    public boolean addPoItems(PoItems poItems) {
        return save(poItems);
    }

    @Override
    public boolean updatePoItems(PoItems poItems) {
        if (poItems.getPoItemId() == null) {
            throw new ServiceException("采购订单明细ID不能为空");
        }
        return updateById(poItems);
    }

    @Override
    public boolean deletePoItems(Integer id) {
        return removeById(id);
    }
}
