package com.sistaaa.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.entity.SoItems;
import com.sistaaa.erp.mapper.SoItemsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.ISoItemsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 销售订单明细表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class SoItemsServiceImpl extends ServiceImpl<SoItemsMapper, SoItems> implements ISoItemsService {

    @Override
    public List<SoItems> findAll() {
        return list();
    }

    @Override
    public List<SoItems> findByOrderId(Integer OrderId) {
        QueryWrapper<SoItems> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", OrderId);
        return list(queryWrapper);
    }

    @Override
    public boolean addSoItems(SoItems soItems) {
        return save(soItems);
    }

    @Override
    public boolean updateSoItems(SoItems soItems) {
        if (soItems.getSoItemId() == null) {
            throw new ServiceException("销售订单明细ID不能为空");
        }
        return updateById(soItems);
    }

    @Override
    public List<Integer> getIdByOrderId(Integer OrderId) {
        QueryWrapper<SoItems> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", OrderId);
        List<SoItems> list = list(queryWrapper);
        List<Integer> ids = new ArrayList<>();
        for (SoItems soItems : list) {
            ids.add(soItems.getSoItemId());
        }
        return ids;
    }

    @Override
    public boolean deleteSoItems(Integer id) {
        return removeById(id);
    }
}
