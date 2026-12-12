package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.OrderCosts;
import com.sistaaa.erp.mapper.OrderCostsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IOrderCostsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单成本核算表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class OrderCostsServiceImpl extends ServiceImpl<OrderCostsMapper, OrderCosts> implements IOrderCostsService {

    @Override
    public List<OrderCosts> findAll() {
        return list();
    }

    @Override
    public boolean addOrderCosts(OrderCosts orderCosts) {
        return save(orderCosts);
    }

    @Override
    public boolean updateOrderCosts(OrderCosts orderCosts) {
        if (orderCosts.getCostId() == null) {
            throw new ServiceException("成本ID不能为空");
        }
        return updateById(orderCosts);
    }

    @Override
    public boolean deleteOrderCosts(Integer id) {
        return removeById(id);
    }
}
